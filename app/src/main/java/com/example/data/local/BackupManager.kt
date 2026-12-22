package com.example.data.local

import androidx.room.withTransaction
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class BackupPreferenciasDto(
    val nombreHogar: String,
    val comensales: Int,
    val ubicacion: String,
    val miembroActivo: String,
    val codigoHogarFamiliar: String
)

@JsonClass(generateAdapter = true)
data class BackupIntegranteDto(
    val nombre: String,
    val dieta: String,
    val activo: Boolean
)

@JsonClass(generateAdapter = true)
data class BackupPlanItemDto(
    val diaCiclo: Int,
    val comidaTipo: String,
    val recetaId: Int,
    val porciones: Int,
    val integranteNombre: String,
    val dieta: String
)

@JsonClass(generateAdapter = true)
data class BackupDespensaDto(
    val ingredienteId: Int?,
    val nombre: String,
    val ubicacion: String,
    val cantidadTexto: String,
    val porcentajeRestante: Int,
    val diasParaVencer: Int?
)

@JsonClass(generateAdapter = true)
data class BackupPresupuestoDto(
    val ciclo: String,
    val montoLimiteUsd: Double,
    val topeCajaUsd: Double
)

@JsonClass(generateAdapter = true)
data class BackupTasaDto(
    val valorVesPorUsd: Double,
    val fuente: String,
    val esManual: Boolean
)

@JsonClass(generateAdapter = true)
data class BackupHistorialDto(
    val etiquetaPeriodo: String,
    val tipoCiclo: String,
    val totalUsd: Double,
    val tasaBcv: Double,
    val ahorroDespensaUsd: Double,
    val cantidadArticulos: Int,
    val fechaMillis: Long
)

@JsonClass(generateAdapter = true)
data class MercaoBackupDto(
    val version: Int = 1,
    val exportedAtMillis: Long,
    val app: String = "MercaoListo",
    val preferencias: BackupPreferenciasDto,
    val presupuesto: BackupPresupuestoDto,
    val tasaBcv: BackupTasaDto,
    val integrantes: List<BackupIntegranteDto>,
    val enDespensaIds: List<Int>,
    val despensa: List<BackupDespensaDto>,
    val planMenu: List<BackupPlanItemDto>,
    val historial: List<BackupHistorialDto>
)

/**
 * Exportación e importación de respaldo local 100% en JSON usando SAF (cero permisos de almacenamiento).
 */
object BackupManager {
    private val moshi = Moshi.Builder().build()
    private val adapter = moshi.adapter(MercaoBackupDto::class.java).indent("  ")

    suspend fun exportToJson(db: MercaoListoDatabase): String {
        val prefs = db.preferenciasDao().getPreferencias() ?: PreferenciasUsuarioEntity()
        val presupuesto = db.presupuestoDao().getPresupuesto() ?: PresupuestoEntity()
        val tasa = db.tasaCambioDao().getTasaBcv() ?: TasaCambioEntity(
            valorVesPorUsd = 64.50,
            fuente = "Caché local",
            fechaActualizacion = System.currentTimeMillis()
        )
        val integrantes = db.integranteDao().getIntegrantesList()
        val catalogo = db.ingredienteDao().getCatalogoList()
        val despensa = db.despensaDao().getDespensaList()
        val plan = db.planMenuDao().getPlanMenuList()
        val historial = db.historialDao().getHistorialList()

        val dto = MercaoBackupDto(
            exportedAtMillis = System.currentTimeMillis(),
            preferencias = BackupPreferenciasDto(
                nombreHogar = prefs.nombreHogar,
                comensales = prefs.comensales,
                ubicacion = prefs.ubicacion,
                miembroActivo = prefs.miembroActivo,
                codigoHogarFamiliar = prefs.codigoHogarFamiliar
            ),
            presupuesto = BackupPresupuestoDto(
                ciclo = presupuesto.ciclo,
                montoLimiteUsd = presupuesto.montoLimiteUsd,
                topeCajaUsd = presupuesto.topeCajaUsd
            ),
            tasaBcv = BackupTasaDto(
                valorVesPorUsd = tasa.valorVesPorUsd,
                fuente = tasa.fuente,
                esManual = tasa.esManual
            ),
            integrantes = integrantes.map {
                BackupIntegranteDto(it.nombre, it.dieta, it.activo)
            },
            enDespensaIds = catalogo.filter { it.enDespensa }.map { it.id },
            despensa = despensa.map {
                BackupDespensaDto(
                    ingredienteId = it.ingredienteId,
                    nombre = it.nombre,
                    ubicacion = it.ubicacion,
                    cantidadTexto = it.cantidadTexto,
                    porcentajeRestante = it.porcentajeRestante,
                    diasParaVencer = it.diasParaVencer
                )
            },
            planMenu = plan.map {
                BackupPlanItemDto(
                    diaCiclo = it.diaCiclo,
                    comidaTipo = it.comidaTipo,
                    recetaId = it.recetaId,
                    porciones = it.porciones,
                    integranteNombre = it.integranteNombre,
                    dieta = it.dieta
                )
            },
            historial = historial.map {
                BackupHistorialDto(
                    etiquetaPeriodo = it.etiquetaPeriodo,
                    tipoCiclo = it.tipoCiclo,
                    totalUsd = it.totalUsd,
                    tasaBcv = it.tasaBcv,
                    ahorroDespensaUsd = it.ahorroDespensaUsd,
                    cantidadArticulos = it.cantidadArticulos,
                    fechaMillis = it.fechaMillis
                )
            }
        )
        return adapter.toJson(dto)
    }

    suspend fun importFromJson(db: MercaoListoDatabase, rawJson: String): Result<Int> {
        return runCatching {
            val dto = adapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("El archivo JSON no tiene el formato de respaldo MercaoListo.")
            val validRecetaIds = db.recetaDao().getAllIds().toSet()

            db.withTransaction {
                val actualPrefs = db.preferenciasDao().getPreferencias() ?: PreferenciasUsuarioEntity()
                db.preferenciasDao().upsertPreferencias(
                    actualPrefs.copy(
                        nombreHogar = dto.preferencias.nombreHogar.ifBlank { actualPrefs.nombreHogar },
                        comensales = dto.preferencias.comensales.coerceIn(1, 16),
                        ubicacion = dto.preferencias.ubicacion.ifBlank { actualPrefs.ubicacion },
                        miembroActivo = dto.preferencias.miembroActivo.ifBlank { actualPrefs.miembroActivo },
                        codigoHogarFamiliar = dto.preferencias.codigoHogarFamiliar.ifBlank { actualPrefs.codigoHogarFamiliar },
                        onboardingCompletado = true
                    )
                )

                db.presupuestoDao().upsertPresupuesto(
                    PresupuestoEntity(
                        id = 1,
                        ciclo = dto.presupuesto.ciclo,
                        montoLimiteUsd = dto.presupuesto.montoLimiteUsd.coerceAtLeast(5.0),
                        topeCajaUsd = dto.presupuesto.topeCajaUsd.coerceAtLeast(5.0),
                        actualizadoEn = System.currentTimeMillis()
                    )
                )

                if (dto.tasaBcv.valorVesPorUsd > 0.0) {
                    db.tasaCambioDao().upsertTasa(
                        TasaCambioEntity(
                            codigo = "BCV_USD",
                            valorVesPorUsd = dto.tasaBcv.valorVesPorUsd,
                            fuente = dto.tasaBcv.fuente.ifBlank { "Respaldo local" },
                            fechaActualizacion = System.currentTimeMillis(),
                            esManual = dto.tasaBcv.esManual
                        )
                    )
                }

                db.integranteDao().clearAll()
                if (dto.integrantes.isNotEmpty()) {
                    db.integranteDao().insertAll(
                        dto.integrantes.map {
                            IntegranteFamiliaEntity(
                                nombre = it.nombre.trim().ifBlank { "Familiar" },
                                dieta = TipoDieta.fromCode(it.dieta).code,
                                activo = it.activo
                            )
                        }
                    )
                }

                val despensaSet = dto.enDespensaIds.toSet()
                db.ingredienteDao().getCatalogoList().forEach { ing ->
                    db.ingredienteDao().updateEnDespensa(ing.id, ing.id in despensaSet)
                }

                db.despensaDao().clearAll()
                db.despensaDao().insertAll(
                    dto.despensa.map {
                        DespensaItemEntity(
                            ingredienteId = it.ingredienteId,
                            nombre = it.nombre,
                            ubicacion = it.ubicacion,
                            cantidadTexto = it.cantidadTexto,
                            porcentajeRestante = it.porcentajeRestante.coerceIn(0, 100),
                            diasParaVencer = it.diasParaVencer
                        )
                    }
                )

                db.planMenuDao().clearAll()
                val planValido = dto.planMenu.filter { it.recetaId in validRecetaIds }
                if (planValido.isNotEmpty()) {
                    db.planMenuDao().insertAllPlan(
                        planValido.map {
                            PlanMenuEntity(
                                diaCiclo = it.diaCiclo.coerceIn(1, 30),
                                comidaTipo = it.comidaTipo,
                                recetaId = it.recetaId,
                                porciones = it.porciones.coerceIn(1, 20),
                                integranteNombre = it.integranteNombre,
                                dieta = TipoDieta.fromCode(it.dieta).code
                            )
                        }
                    )
                }

                db.historialDao().clearAll()
                db.historialDao().insertAll(
                    dto.historial.map {
                        HistorialCompraEntity(
                            etiquetaPeriodo = it.etiquetaPeriodo,
                            tipoCiclo = it.tipoCiclo,
                            totalUsd = it.totalUsd,
                            tasaBcv = it.tasaBcv,
                            ahorroDespensaUsd = it.ahorroDespensaUsd,
                            cantidadArticulos = it.cantidadArticulos,
                            fechaMillis = it.fechaMillis
                        )
                    }
                )
            }
            dto.planMenu.size + dto.integrantes.size + dto.despensa.size
        }
    }
}
