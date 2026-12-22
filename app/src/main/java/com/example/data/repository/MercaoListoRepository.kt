package com.example.data.repository

import android.content.Context
import com.example.data.local.ActividadFamiliarEntity
import com.example.data.local.BackupManager
import com.example.data.local.CicloCompra
import com.example.data.local.DespensaItemEntity
import com.example.data.local.HistorialCompraEntity
import com.example.data.local.IngredienteCatalogoEntity
import com.example.data.local.IntegranteFamiliaEntity
import com.example.data.local.ListaCompraItemEntity
import com.example.data.local.MercaoListoDatabase
import com.example.data.local.PlanMenuEntity
import com.example.data.local.PreferenciasUsuarioEntity
import com.example.data.local.PresupuestoEntity
import com.example.data.local.RecetaEntity
import com.example.data.local.SeedDataProvider
import com.example.data.local.SustitutoEntity
import com.example.data.local.TasaCambioEntity
import com.example.data.local.TipoDieta
import com.example.data.remote.BcvApiService
import com.example.domain.ConsolidacionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Repositorio 100% Offline-First sobre Room/SQLite con soporte para:
 * - Perfiles familiares por dieta
 * - Catálogo paginado de 700 recetas
 * - Consolidación inteligente multi-dieta sin duplicados
 * - Modo Caja ("Tope en Mano")
 * - Respaldo y restauración local JSON
 */
class MercaoListoRepository(
    private val appContext: Context,
    private val db: MercaoListoDatabase,
    private val bcvApi: BcvApiService
) {
    val preferenciasFlow: Flow<PreferenciasUsuarioEntity?> = db.preferenciasDao().observePreferencias()
    val integrantesFlow: Flow<List<IntegranteFamiliaEntity>> = db.integranteDao().observeIntegrantes()
    val recetasDestacadasFlow: Flow<List<RecetaEntity>> = db.recetaDao().observeRecetasDestacadas(40)
    val recetasEconomicasFlow: Flow<List<RecetaEntity>> = db.recetaDao().observeEconomicas(24)
    val catalogoFlow: Flow<List<IngredienteCatalogoEntity>> = db.ingredienteDao().observeCatalogo()
    val planMenuFlow: Flow<List<PlanMenuEntity>> = db.planMenuDao().observePlanMenu()
    val listaCompraFlow: Flow<List<ListaCompraItemEntity>> = db.listaCompraDao().observeLista()
    val despensaFlow: Flow<List<DespensaItemEntity>> = db.despensaDao().observeDespensa()
    val historialFlow: Flow<List<HistorialCompraEntity>> = db.historialDao().observeHistorial()
    val sustitutosFlow: Flow<List<SustitutoEntity>> = db.sustitutosDao().observeTodosSustitutos()
    val actividadFamiliarFlow: Flow<List<ActividadFamiliarEntity>> = db.actividadFamiliarDao().observeActividad()
    val presupuestoFlow: Flow<PresupuestoEntity?> = db.presupuestoDao().observePresupuesto()
    val tasaBcvFlow: Flow<TasaCambioEntity?> = db.tasaCambioDao().observeTasaBcv()

    fun observeRecetaPorId(recetaId: Int): Flow<RecetaEntity?> =
        db.recetaDao().observeById(recetaId)

    fun observeCatalogoFiltrado(
        tipo: String?,
        momento: String?,
        dieta: String?,
        query: String,
        ordenEconomico: Boolean,
        limit: Int
    ): Flow<List<RecetaEntity>> =
        db.recetaDao().observeCatalogoFiltrado(tipo, momento, dieta, query, ordenEconomico, limit)

    fun observeConteoFiltrado(
        tipo: String?,
        momento: String?,
        dieta: String?,
        query: String
    ): Flow<Int> = db.recetaDao().observeConteoFiltrado(tipo, momento, dieta, query)

    suspend fun inicializarYConsolidar() = withContext(Dispatchers.IO) {
        SeedDataProvider.seedIfEmpty(appContext, db)
        recalcularListaConsolidada()
    }

    suspend fun recalcularListaConsolidada() = withContext(Dispatchers.IO) {
        val presupuesto = db.presupuestoDao().getPresupuesto()
        val prefs = db.preferenciasDao().getPreferencias() ?: PreferenciasUsuarioEntity()
        val ciclo = CicloCompra.entries.firstOrNull { it.name == presupuesto?.ciclo } ?: CicloCompra.QUINCENAL
        val plan = db.planMenuDao().getPlanMenuList()
        val recetaIds = plan.map { it.recetaId }.distinct()
        val recetasPlan = if (recetaIds.isNotEmpty()) db.recetaDao().getByIds(recetaIds) else emptyList()
        val catalogo = db.ingredienteDao().getCatalogoList()
        val despensaNombres = db.despensaDao().getDespensaList()
            .filter { it.porcentajeRestante >= 25 }
            .map { it.nombre }
            .toSet()

        val snapshot = db.listaCompraDao().getListaSnapshot().filter { !it.esExtraManual }
        val previos = snapshot.associate { it.ingredienteId to it.comprado }
        val miembros = snapshot.associate { it.ingredienteId to it.actualizadoPor }

        val resultado = ConsolidacionEngine.consolidarDesdeCatalogoJson(
            planMenu = plan,
            diasCiclo = ciclo.dias,
            recetas = recetasPlan,
            catalogo = catalogo,
            nombresDespensaExtras = despensaNombres,
            estadosCompradosPrevios = previos,
            miembrosPrevios = miembros,
            miembroPorDefecto = prefs.miembroActivo
        )

        db.listaCompraDao().replaceGeneratedItems(resultado.itemsGenerados)
    }

    // --- Perfiles Familiares ---

    suspend fun agregarIntegrante(nombre: String, dieta: TipoDieta) = withContext(Dispatchers.IO) {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) return@withContext
        db.integranteDao().insert(IntegranteFamiliaEntity(nombre = limpio, dieta = dieta.code))
        db.actividadFamiliarDao().insert(
            ActividadFamiliarEntity(
                miembro = limpio,
                accion = "se agregó con perfil ${dieta.label}",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun actualizarIntegrante(id: Int, nombre: String, dieta: TipoDieta, activo: Boolean) =
        withContext(Dispatchers.IO) {
            val limpio = nombre.trim().ifBlank { "Familiar" }
            db.integranteDao().update(id, limpio, dieta.code, activo)
        }

    suspend fun eliminarIntegrante(id: Int) = withContext(Dispatchers.IO) {
        db.integranteDao().deleteById(id)
    }

    // --- Onboarding y Preferencias ---

    suspend fun completarOnboarding(
        nombreHogar: String,
        comensales: Int,
        ciclo: CicloCompra,
        presupuestoOpcionalUsd: Double?
    ) = withContext(Dispatchers.IO) {
        val actual = db.preferenciasDao().getPreferencias() ?: PreferenciasUsuarioEntity()
        val nombreLimpio = nombreHogar.trim().ifBlank { "María" }
        db.preferenciasDao().upsertPreferencias(
            actual.copy(
                nombreHogar = nombreLimpio,
                miembroActivo = nombreLimpio,
                comensales = comensales.coerceIn(1, 16),
                onboardingCompletado = true
            )
        )
        val pActual = db.presupuestoDao().getPresupuesto() ?: PresupuestoEntity()
        db.presupuestoDao().upsertPresupuesto(
            pActual.copy(
                ciclo = ciclo.name,
                montoLimiteUsd = if (presupuestoOpcionalUsd != null && presupuestoOpcionalUsd > 0.0) {
                    presupuestoOpcionalUsd
                } else pActual.montoLimiteUsd,
                actualizadoEn = System.currentTimeMillis()
            )
        )
        recalcularListaConsolidada()
    }

    suspend fun reabrirOnboarding() = withContext(Dispatchers.IO) {
        val actual = db.preferenciasDao().getPreferencias() ?: PreferenciasUsuarioEntity()
        db.preferenciasDao().upsertPreferencias(actual.copy(onboardingCompletado = false))
    }

    suspend fun actualizarPreferenciasHogar(nombre: String, comensales: Int, ubicacion: String) =
        withContext(Dispatchers.IO) {
            val actual = db.preferenciasDao().getPreferencias() ?: PreferenciasUsuarioEntity()
            db.preferenciasDao().upsertPreferencias(
                actual.copy(
                    nombreHogar = nombre.trim().ifBlank { actual.nombreHogar },
                    comensales = comensales.coerceIn(1, 16),
                    ubicacion = ubicacion.trim().ifBlank { actual.ubicacion }
                )
            )
        }

    suspend fun cambiarMiembroActivo(miembro: String) = withContext(Dispatchers.IO) {
        val actual = db.preferenciasDao().getPreferencias() ?: PreferenciasUsuarioEntity()
        db.preferenciasDao().upsertPreferencias(actual.copy(miembroActivo = miembro))
    }

    // --- Presupuesto, Ciclos, Tope en Mano y Tasa BCV ---

    suspend fun actualizarCiclo(ciclo: CicloCompra) = withContext(Dispatchers.IO) {
        val actual = db.presupuestoDao().getPresupuesto() ?: PresupuestoEntity()
        db.presupuestoDao().upsertPresupuesto(
            actual.copy(ciclo = ciclo.name, actualizadoEn = System.currentTimeMillis())
        )
        recalcularListaConsolidada()
    }

    suspend fun actualizarPresupuestoUsd(montoUsd: Double) = withContext(Dispatchers.IO) {
        val actual = db.presupuestoDao().getPresupuesto() ?: PresupuestoEntity()
        db.presupuestoDao().upsertPresupuesto(
            actual.copy(montoLimiteUsd = montoUsd.coerceAtLeast(5.0), actualizadoEn = System.currentTimeMillis())
        )
    }

    suspend fun actualizarTopeCajaUsd(topeUsd: Double) = withContext(Dispatchers.IO) {
        val actual = db.presupuestoDao().getPresupuesto() ?: PresupuestoEntity()
        db.presupuestoDao().upsertPresupuesto(
            actual.copy(topeCajaUsd = topeUsd.coerceAtLeast(1.0), actualizadoEn = System.currentTimeMillis())
        )
    }

    suspend fun guardarTasaManual(valorVes: Double) = withContext(Dispatchers.IO) {
        if (valorVes <= 0.0) return@withContext
        db.tasaCambioDao().upsertTasa(
            TasaCambioEntity(
                codigo = "BCV_USD",
                valorVesPorUsd = ConsolidacionEngine.redondear2Decimales(valorVes),
                fuente = "Manual (Offline)",
                fechaActualizacion = System.currentTimeMillis(),
                esManual = true
            )
        )
    }

    suspend fun sincronizarTasaBcv(): Result<Double> = withContext(Dispatchers.IO) {
        try {
            val response = bcvApi.getTasaOficialBcv()
            val tasa = response.promedio
            if (tasa != null && tasa > 0.0) {
                db.tasaCambioDao().upsertTasa(
                    TasaCambioEntity(
                        codigo = "BCV_USD",
                        valorVesPorUsd = ConsolidacionEngine.redondear2Decimales(tasa),
                        fuente = "BCV Oficial (en línea)",
                        fechaActualizacion = System.currentTimeMillis(),
                        esManual = false
                    )
                )
                Result.success(tasa)
            } else {
                Result.failure(IllegalStateException("Respuesta sin tasa válida"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Lista de Compras y Actividad Familiar ---

    suspend fun toggleEnDespensa(ingredienteId: Int, enDespensa: Boolean) = withContext(Dispatchers.IO) {
        if (ingredienteId < 50_000) {
            db.ingredienteDao().updateEnDespensa(ingredienteId, enDespensa)
            recalcularListaConsolidada()
        } else {
            val item = db.listaCompraDao().getListaSnapshot().firstOrNull { it.ingredienteId == ingredienteId }
            if (item != null) {
                if (enDespensa) {
                    db.despensaDao().insertItem(
                        DespensaItemEntity(
                            nombre = item.nombre,
                            ubicacion = "Despensa",
                            cantidadTexto = "${item.cantidadTotal} ${item.unidadBase}",
                            porcentajeRestante = 100
                        )
                    )
                }
                recalcularListaConsolidada()
            }
        }
    }

    suspend fun toggleItemComprado(item: ListaCompraItemEntity) = withContext(Dispatchers.IO) {
        val miembro = db.preferenciasDao().getPreferencias()?.miembroActivo ?: "María"
        val nuevoEstado = !item.comprado
        db.listaCompraDao().updateComprado(item.ingredienteId, nuevoEstado, miembro)
        val accion = if (nuevoEstado) "metió \"${item.nombre}\" al carrito" else "sacó \"${item.nombre}\" del carrito"
        db.actividadFamiliarDao().insert(
            ActividadFamiliarEntity(miembro = miembro, accion = accion, timestampMillis = System.currentTimeMillis())
        )
    }

    suspend fun actualizarCantidadLista(item: ListaCompraItemEntity, delta: Double) = withContext(Dispatchers.IO) {
        val nuevaCantidad = (item.cantidadTotal + delta).coerceAtLeast(0.25)
        val redondeada = ConsolidacionEngine.redondear2Decimales(nuevaCantidad)
        val nuevoSubtotal = ConsolidacionEngine.redondear2Decimales(redondeada * item.precioUnitarioUsd)
        val miembro = db.preferenciasDao().getPreferencias()?.miembroActivo ?: "María"
        db.listaCompraDao().updateCantidad(item.ingredienteId, redondeada, nuevoSubtotal, miembro)
    }

    suspend fun agregarProductoManual(
        nombre: String,
        cantidad: Double,
        unidad: String,
        pasilloId: Int,
        precioUnitarioUsd: Double
    ) = withContext(Dispatchers.IO) {
        val miembro = db.preferenciasDao().getPreferencias()?.miembroActivo ?: "María"
        val fakeId = (System.currentTimeMillis() % 100_000).toInt() + 900_000
        val cant = cantidad.coerceAtLeast(0.1)
        val precio = precioUnitarioUsd.coerceAtLeast(0.05)
        db.listaCompraDao().insertItem(
            ListaCompraItemEntity(
                ingredienteId = fakeId,
                nombre = nombre.trim(),
                unidadBase = unidad,
                cantidadTotal = ConsolidacionEngine.redondear2Decimales(cant),
                pasilloId = pasilloId,
                precioUnitarioUsd = ConsolidacionEngine.redondear2Decimales(precio),
                subtotalUsd = ConsolidacionEngine.redondear2Decimales(cant * precio),
                comprado = false,
                excluidoPorDespensa = false,
                esExtraManual = true,
                recetasOrigen = "Agregado",
                actualizadoPor = miembro
            )
        )
        db.actividadFamiliarDao().insert(
            ActividadFamiliarEntity(
                miembro = miembro,
                accion = "agregó \"${nombre.trim()}\"",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun eliminarItemLista(ingredienteId: Int) = withContext(Dispatchers.IO) {
        db.listaCompraDao().deleteItem(ingredienteId)
    }

    suspend fun actualizarPrecioDesdeEscaner(
        ingredienteId: Int?,
        nombreProducto: String,
        precioAnaquelUsd: Double,
        cantidad: Double,
        sumarALista: Boolean
    ) = withContext(Dispatchers.IO) {
        val miembro = db.preferenciasDao().getPreferencias()?.miembroActivo ?: "María"
        if (ingredienteId != null && ingredienteId < 50_000) {
            db.ingredienteDao().updatePrecioReferencial(ingredienteId, precioAnaquelUsd)
        }
        if (sumarALista) {
            val existente = if (ingredienteId != null) {
                db.listaCompraDao().getListaSnapshot().firstOrNull { it.ingredienteId == ingredienteId }
            } else null
            if (existente != null) {
                val nuevaCant = ConsolidacionEngine.redondear2Decimales(existente.cantidadTotal + cantidad)
                db.listaCompraDao().insertItem(
                    existente.copy(
                        cantidadTotal = nuevaCant,
                        precioUnitarioUsd = ConsolidacionEngine.redondear2Decimales(precioAnaquelUsd),
                        subtotalUsd = ConsolidacionEngine.redondear2Decimales(nuevaCant * precioAnaquelUsd),
                        comprado = true,
                        actualizadoPor = miembro
                    )
                )
            } else {
                agregarProductoManual(nombreProducto, cantidad, "unid", 2, precioAnaquelUsd)
            }
            db.actividadFamiliarDao().insert(
                ActividadFamiliarEntity(
                    miembro = miembro,
                    accion = "escaneó \"$nombreProducto\" (${String.format(Locale.US, "$%.2f", precioAnaquelUsd)})",
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun aplicarSustituto(
        itemOriginal: ListaCompraItemEntity,
        sustituto: SustitutoEntity
    ) = withContext(Dispatchers.IO) {
        val miembro = db.preferenciasDao().getPreferencias()?.miembroActivo ?: "María"
        val nuevoSubtotal = ConsolidacionEngine.redondear2Decimales(itemOriginal.cantidadTotal * sustituto.precioUnitarioUsd)
        db.listaCompraDao().insertItem(
            itemOriginal.copy(
                nombre = sustituto.nombreSustituto,
                unidadBase = sustituto.unidadBase,
                pasilloId = sustituto.pasilloId,
                precioUnitarioUsd = sustituto.precioUnitarioUsd,
                subtotalUsd = nuevoSubtotal,
                actualizadoPor = miembro,
                reemplazaANombre = itemOriginal.nombre
            )
        )
        db.actividadFamiliarDao().insert(
            ActividadFamiliarEntity(
                miembro = miembro,
                accion = "sustituyó \"${itemOriginal.nombre}\" por \"${sustituto.nombreSustituto}\"",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    // --- Planificador de Menús ---

    suspend fun agregarRecetaAlPlan(
        diaCiclo: Int,
        comidaTipo: String,
        recetaId: Int,
        porciones: Int,
        integranteId: Int? = null,
        integranteNombre: String = "Hogar",
        dieta: String = TipoDieta.ESTANDAR.code
    ) = withContext(Dispatchers.IO) {
        db.planMenuDao().insertPlanItem(
            PlanMenuEntity(
                diaCiclo = diaCiclo,
                comidaTipo = comidaTipo,
                recetaId = recetaId,
                porciones = porciones.coerceAtLeast(1),
                integranteId = integranteId,
                integranteNombre = integranteNombre,
                dieta = dieta
            )
        )
        recalcularListaConsolidada()
    }

    suspend fun eliminarDelPlan(planId: Int) = withContext(Dispatchers.IO) {
        db.planMenuDao().deletePlanItem(planId)
        recalcularListaConsolidada()
    }

    suspend fun actualizarPorcionesPlan(planId: Int, porciones: Int) = withContext(Dispatchers.IO) {
        db.planMenuDao().updatePorciones(planId, porciones.coerceIn(1, 20))
        recalcularListaConsolidada()
    }

    // --- Despensa ---

    suspend fun agregarItemDespensa(
        nombre: String,
        ubicacion: String,
        cantidadTexto: String,
        porcentaje: Int,
        diasVencer: Int?
    ) = withContext(Dispatchers.IO) {
        db.despensaDao().insertItem(
            DespensaItemEntity(
                nombre = nombre.trim(),
                ubicacion = ubicacion,
                cantidadTexto = cantidadTexto.trim().ifBlank { "1 unid" },
                porcentajeRestante = porcentaje.coerceIn(0, 100),
                diasParaVencer = diasVencer
            )
        )
        recalcularListaConsolidada()
    }

    suspend fun actualizarPorcentajeDespensa(id: Int, porcentaje: Int) = withContext(Dispatchers.IO) {
        db.despensaDao().updatePorcentaje(id, porcentaje.coerceIn(0, 100))
        recalcularListaConsolidada()
    }

    suspend fun eliminarItemDespensa(id: Int) = withContext(Dispatchers.IO) {
        db.despensaDao().deleteItem(id)
        recalcularListaConsolidada()
    }

    // --- Historial ---

    suspend fun registrarCompraEnHistorial() = withContext(Dispatchers.IO) {
        val items = db.listaCompraDao().getListaSnapshot()
        val activos = items.filter { !it.excluidoPorDespensa }
        val total = ConsolidacionEngine.redondear2Decimales(activos.sumOf { it.subtotalUsd })
        val ahorro = ConsolidacionEngine.redondear2Decimales(items.filter { it.excluidoPorDespensa }.sumOf { it.subtotalUsd })
        val tasa = db.tasaCambioDao().getTasaBcv()?.valorVesPorUsd ?: 64.50
        val mesFormato = SimpleDateFormat("dd MMM", Locale.Builder().setLanguage("es").setRegion("VE").build())
        val etiqueta = mesFormato.format(Date())

        db.historialDao().insertCompra(
            HistorialCompraEntity(
                etiquetaPeriodo = etiqueta,
                tipoCiclo = "Quincenal",
                totalUsd = total,
                tasaBcv = tasa,
                ahorroDespensaUsd = ahorro,
                cantidadArticulos = activos.size,
                fechaMillis = System.currentTimeMillis()
            )
        )
    }

    // --- Respaldo y Restauración local en JSON ---

    suspend fun exportarBackupJson(): String = withContext(Dispatchers.IO) {
        BackupManager.exportToJson(db)
    }

    suspend fun importarBackupJson(rawJson: String): Result<Int> = withContext(Dispatchers.IO) {
        val res = BackupManager.importFromJson(db, rawJson)
        if (res.isSuccess) {
            recalcularListaConsolidada()
        }
        res
    }

    suspend fun obtenerRecetasPorIds(ids: List<Int>): List<RecetaEntity> = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) emptyList() else db.recetaDao().getByIds(ids)
    }
}
