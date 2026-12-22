package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction

@Database(
    entities = [
        PreferenciasUsuarioEntity::class,
        IntegranteFamiliaEntity::class,
        RecetaEntity::class,
        IngredienteCatalogoEntity::class,
        PlanMenuEntity::class,
        ListaCompraItemEntity::class,
        DespensaItemEntity::class,
        HistorialCompraEntity::class,
        SustitutoEntity::class,
        ActividadFamiliarEntity::class,
        PresupuestoEntity::class,
        TasaCambioEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MercaoListoDatabase : RoomDatabase() {
    abstract fun preferenciasDao(): PreferenciasDao
    abstract fun integranteDao(): IntegranteDao
    abstract fun recetaDao(): RecetaDao
    abstract fun ingredienteDao(): IngredienteDao
    abstract fun planMenuDao(): PlanMenuDao
    abstract fun listaCompraDao(): ListaCompraDao
    abstract fun despensaDao(): DespensaDao
    abstract fun historialDao(): HistorialDao
    abstract fun sustitutosDao(): SustitutosDao
    abstract fun actividadFamiliarDao(): ActividadFamiliarDao
    abstract fun presupuestoDao(): PresupuestoDao
    abstract fun tasaCambioDao(): TasaCambioDao

    companion object {
        @Volatile
        private var INSTANCE: MercaoListoDatabase? = null

        fun getInstance(context: Context): MercaoListoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MercaoListoDatabase::class.java,
                    "mercaolisto_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

/**
 * Inicializador 100% offline: carga el catálogo masivo de 700 recetas desde assets/menus_catalog.json
 * y siembra perfiles familiares, canasta referencial, despensa y sustitutos en una sola transacción rápida.
 */
object SeedDataProvider {

    suspend fun seedIfEmpty(context: Context, db: MercaoListoDatabase) {
        val necesitaRecetas = db.recetaDao().count() == 0
        val necesitaPrefs = db.preferenciasDao().getPreferencias() == null

        if (!necesitaRecetas && !necesitaPrefs) return

        val recetasAssets = if (necesitaRecetas) {
            CatalogJsonLoader.loadFromAssets(context)
        } else emptyList()

        db.withTransaction {
            if (necesitaRecetas && recetasAssets.isNotEmpty()) {
                db.recetaDao().insertRecetas(recetasAssets)
            }

            if (necesitaPrefs) {
                db.preferenciasDao().upsertPreferencias(
                    PreferenciasUsuarioEntity(
                        id = 1,
                        nombreHogar = "María",
                        comensales = 4,
                        ubicacion = "Caracas, Venezuela",
                        onboardingCompletado = false,
                        miembroActivo = "María",
                        codigoHogarFamiliar = "MERC-4821"
                    )
                )

                db.integranteDao().insertAll(
                    listOf(
                        IntegranteFamiliaEntity(nombre = "María", dieta = TipoDieta.ESTANDAR.code),
                        IntegranteFamiliaEntity(nombre = "Carlos", dieta = TipoDieta.SIN_LACTOSA.code),
                        IntegranteFamiliaEntity(nombre = "Ana", dieta = TipoDieta.SIN_GLUTEN.code),
                        IntegranteFamiliaEntity(nombre = "Luis", dieta = TipoDieta.VEGANO.code)
                    )
                )

                db.tasaCambioDao().upsertTasa(
                    TasaCambioEntity(
                        codigo = "BCV_USD",
                        valorVesPorUsd = 64.50,
                        fuente = "Caché BCV inicial (Offline)",
                        fechaActualizacion = System.currentTimeMillis(),
                        esManual = false
                    )
                )

                db.presupuestoDao().upsertPresupuesto(
                    PresupuestoEntity(
                        id = 1,
                        ciclo = CicloCompra.QUINCENAL.name,
                        montoLimiteUsd = 95.0,
                        topeCajaUsd = 40.0,
                        actualizadoEn = System.currentTimeMillis()
                    )
                )

                val catalogo = listOf(
                    // Verduras/Hortalizas (id = 1)
                    IngredienteCatalogoEntity(1, "Cebolla", "kg", 1, 1.80, false, false, 1.65),
                    IngredienteCatalogoEntity(2, "Ají dulce", "kg", 1, 3.20, false, false, 3.00),
                    IngredienteCatalogoEntity(3, "Tomate perita", "kg", 1, 1.95, false, false, 1.90),
                    IngredienteCatalogoEntity(4, "Ajo", "unid", 1, 0.45, false, false, 0.45),
                    IngredienteCatalogoEntity(5, "Plátano maduro", "unid", 1, 0.55, false, false, 0.50),
                    IngredienteCatalogoEntity(6, "Papas", "kg", 1, 1.60, false, false, 1.55),
                    IngredienteCatalogoEntity(7, "Zanahoria", "kg", 1, 1.50, false, false, 1.50),
                    IngredienteCatalogoEntity(8, "Cilantro fresco", "unid", 1, 0.60, false, false, 0.60),
                    IngredienteCatalogoEntity(9, "Aguacate", "unid", 1, 1.25, false, false, 1.20),
                    IngredienteCatalogoEntity(10, "Pimentón", "kg", 1, 2.40, false, false, 2.30),
                    // Víveres (id = 2)
                    IngredienteCatalogoEntity(11, "Harina de maíz precocida", "kg", 2, 1.20, false, true, 1.20),
                    IngredienteCatalogoEntity(12, "Arroz blanco", "kg", 2, 1.45, false, true, 1.40),
                    IngredienteCatalogoEntity(13, "Caraotas negras", "kg", 2, 2.60, false, false, 2.50),
                    IngredienteCatalogoEntity(14, "Aceite vegetal", "L", 2, 2.90, true, true, 2.85),
                    IngredienteCatalogoEntity(15, "Sal refinada", "kg", 2, 0.90, true, true, 0.90),
                    IngredienteCatalogoEntity(16, "Papelón / Azúcar", "kg", 2, 1.55, false, true, 1.50),
                    IngredienteCatalogoEntity(17, "Pasta corta", "kg", 2, 1.70, false, false, 1.65),
                    IngredienteCatalogoEntity(18, "Mayonesa", "unid", 2, 3.10, false, false, 2.95),
                    IngredienteCatalogoEntity(19, "Comino y onoto", "unid", 2, 1.20, true, true, 1.20),
                    // Carnicería/Charcutería (id = 3)
                    IngredienteCatalogoEntity(20, "Carne para mechar", "kg", 3, 7.50, false, false, 7.20),
                    IngredienteCatalogoEntity(21, "Pechuga de pollo", "kg", 3, 6.20, false, false, 5.80),
                    IngredienteCatalogoEntity(22, "Carne molida", "kg", 3, 6.90, false, false, 6.70),
                    // Lácteos/Sin Lactosa (id = 4)
                    IngredienteCatalogoEntity(23, "Queso blanco duro", "kg", 4, 5.94, false, false, 5.50),
                    IngredienteCatalogoEntity(24, "Huevos", "unid", 4, 0.18, false, false, 0.16),
                    IngredienteCatalogoEntity(25, "Leche en polvo", "kg", 4, 7.20, false, false, 7.00),
                    IngredienteCatalogoEntity(26, "Margarina / Mantequilla", "unid", 4, 2.35, false, false, 2.25),
                    // Limpieza (id = 5)
                    IngredienteCatalogoEntity(27, "Detergente en polvo", "kg", 5, 3.50, false, false, 3.40),
                    IngredienteCatalogoEntity(28, "Jabón de baño (pack 3)", "unid", 5, 2.80, false, false, 2.75),
                    IngredienteCatalogoEntity(29, "Lavaplatos líquido", "unid", 5, 2.20, false, false, 2.15),
                    IngredienteCatalogoEntity(30, "Papel higiénico (pack 4)", "unid", 5, 2.65, false, false, 2.60)
                )
                db.ingredienteDao().insertCatalogo(catalogo)

                val allIds = db.recetaDao().getAllIds().toSet()
                fun validId(candidate: Int): Int = if (candidate in allIds) candidate else allIds.firstOrNull() ?: 1

                val planInicial = listOf(
                    PlanMenuEntity(diaCiclo = 1, comidaTipo = "Desayuno", recetaId = validId(1), porciones = 4, integranteNombre = "María", dieta = TipoDieta.ESTANDAR.code),
                    PlanMenuEntity(diaCiclo = 1, comidaTipo = "Almuerzo", recetaId = validId(35), porciones = 4, integranteNombre = "María", dieta = TipoDieta.ESTANDAR.code),
                    PlanMenuEntity(diaCiclo = 1, comidaTipo = "Almuerzo", recetaId = validId(135), porciones = 2, integranteNombre = "Ana", dieta = TipoDieta.SIN_GLUTEN.code),
                    PlanMenuEntity(diaCiclo = 2, comidaTipo = "Almuerzo", recetaId = validId(235), porciones = 2, integranteNombre = "Luis", dieta = TipoDieta.VEGANO.code),
                    PlanMenuEntity(diaCiclo = 2, comidaTipo = "Cena", recetaId = validId(370), porciones = 2, integranteNombre = "Carlos", dieta = TipoDieta.SIN_LACTOSA.code),
                    PlanMenuEntity(diaCiclo = 3, comidaTipo = "Almuerzo", recetaId = validId(38), porciones = 4, integranteNombre = "María", dieta = TipoDieta.ESTANDAR.code),
                    PlanMenuEntity(diaCiclo = 4, comidaTipo = "Postre", recetaId = validId(401), porciones = 4, integranteNombre = "Hogar", dieta = TipoDieta.ESTANDAR.code)
                )
                db.planMenuDao().insertAllPlan(planInicial)

                val despensaInicial = listOf(
                    DespensaItemEntity(ingredienteId = 23, nombre = "Queso blanco duro", ubicacion = "Nevera", cantidadTexto = "400 g", porcentajeRestante = 45, diasParaVencer = 2),
                    DespensaItemEntity(ingredienteId = 11, nombre = "Harina de maíz precocida", ubicacion = "Despensa", cantidadTexto = "1.2 kg", porcentajeRestante = 60, diasParaVencer = null),
                    DespensaItemEntity(ingredienteId = 14, nombre = "Aceite vegetal", ubicacion = "Despensa", cantidadTexto = "1 Litro", porcentajeRestante = 80, diasParaVencer = null),
                    DespensaItemEntity(ingredienteId = 13, nombre = "Caraotas negras", ubicacion = "Despensa", cantidadTexto = "800 g", porcentajeRestante = 50, diasParaVencer = null),
                    DespensaItemEntity(ingredienteId = 5, nombre = "Plátano maduro", ubicacion = "Nevera", cantidadTexto = "3 unid", porcentajeRestante = 65, diasParaVencer = 4),
                    DespensaItemEntity(ingredienteId = 15, nombre = "Sal refinada", ubicacion = "Despensa", cantidadTexto = "700 g", porcentajeRestante = 70, diasParaVencer = null),
                    DespensaItemEntity(ingredienteId = 19, nombre = "Comino y onoto", ubicacion = "Despensa", cantidadTexto = "1 frasco", porcentajeRestante = 85, diasParaVencer = null)
                )
                db.despensaDao().insertAll(despensaInicial)

                val sustitutos = listOf(
                    SustitutoEntity(ingredienteOrigenId = 21, nombreSustituto = "Muslos de pollo con hueso", unidadBase = "kg", precioUnitarioUsd = 3.50, etiqueta = "Rinde más · Económico", pasilloId = 3),
                    SustitutoEntity(ingredienteOrigenId = 21, nombreSustituto = "Carne de guisar", unidadBase = "kg", precioUnitarioUsd = 5.10, etiqueta = "Sustituto de proteína", pasilloId = 3),
                    SustitutoEntity(ingredienteOrigenId = 21, nombreSustituto = "Lentejas secas", unidadBase = "kg", precioUnitarioUsd = 1.80, etiqueta = "Ahorro máximo", pasilloId = 2),
                    SustitutoEntity(ingredienteOrigenId = 20, nombreSustituto = "Pechuga de pollo", unidadBase = "kg", precioUnitarioUsd = 5.40, etiqueta = "Más rendidora", pasilloId = 3),
                    SustitutoEntity(ingredienteOrigenId = 20, nombreSustituto = "Carne molida criolla", unidadBase = "kg", precioUnitarioUsd = 6.20, etiqueta = "Sustituto directo", pasilloId = 3),
                    SustitutoEntity(ingredienteOrigenId = 20, nombreSustituto = "Soya texturizada", unidadBase = "kg", precioUnitarioUsd = 2.90, etiqueta = "Opción vegana económica", pasilloId = 2),
                    SustitutoEntity(ingredienteOrigenId = 23, nombreSustituto = "Queso paisa blanco", unidadBase = "kg", precioUnitarioUsd = 4.90, etiqueta = "Suave y rendidor", pasilloId = 4),
                    SustitutoEntity(ingredienteOrigenId = 23, nombreSustituto = "Requesón criollo", unidadBase = "kg", precioUnitarioUsd = 3.20, etiqueta = "Opción económica", pasilloId = 4),
                    SustitutoEntity(ingredienteOrigenId = 5, nombreSustituto = "Batata / Boniato", unidadBase = "kg", precioUnitarioUsd = 1.10, etiqueta = "Dulce natural · Económica", pasilloId = 1),
                    SustitutoEntity(ingredienteOrigenId = 5, nombreSustituto = "Yuca sancochada", unidadBase = "kg", precioUnitarioUsd = 0.95, etiqueta = "Clásico del hogar", pasilloId = 1),
                    SustitutoEntity(ingredienteOrigenId = 9, nombreSustituto = "Ensalada rallada de repollo", unidadBase = "unid", precioUnitarioUsd = 0.70, etiqueta = "Fresca y económica", pasilloId = 1)
                )
                db.sustitutosDao().insertAll(sustitutos)

                val now = System.currentTimeMillis()
                val unDia = 86_400_000L
                db.historialDao().insertAll(
                    listOf(
                        HistorialCompraEntity(etiquetaPeriodo = "Oct", tipoCiclo = "Mensual", totalUsd = 76.50, tasaBcv = 58.20, ahorroDespensaUsd = 8.30, cantidadArticulos = 32, fechaMillis = now - 60 * unDia),
                        HistorialCompraEntity(etiquetaPeriodo = "Nov", tipoCiclo = "Mensual", totalUsd = 81.20, tasaBcv = 61.40, ahorroDespensaUsd = 10.10, cantidadArticulos = 34, fechaMillis = now - 30 * unDia),
                        HistorialCompraEntity(etiquetaPeriodo = "Dic", tipoCiclo = "Mensual", totalUsd = 84.20, tasaBcv = 64.50, ahorroDespensaUsd = 12.40, cantidadArticulos = 36, fechaMillis = now - 2 * unDia),
                        HistorialCompraEntity(etiquetaPeriodo = "Q1 Nov", tipoCiclo = "Quincenal", totalUsd = 39.80, tasaBcv = 60.80, ahorroDespensaUsd = 4.90, cantidadArticulos = 22, fechaMillis = now - 40 * unDia),
                        HistorialCompraEntity(etiquetaPeriodo = "Q2 Nov", tipoCiclo = "Quincenal", totalUsd = 41.40, tasaBcv = 62.00, ahorroDespensaUsd = 5.20, cantidadArticulos = 24, fechaMillis = now - 24 * unDia),
                        HistorialCompraEntity(etiquetaPeriodo = "Q1 Dic", tipoCiclo = "Quincenal", totalUsd = 42.10, tasaBcv = 64.50, ahorroDespensaUsd = 6.20, cantidadArticulos = 26, fechaMillis = now - 8 * unDia)
                    )
                )

                db.actividadFamiliarDao().insertAll(
                    listOf(
                        ActividadFamiliarEntity(miembro = "Carlos", accion = "activó perfil Sin lactosa en el plan", timestampMillis = now - 120_000L),
                        ActividadFamiliarEntity(miembro = "Ana", accion = "consolidó menú Sin gluten", timestampMillis = now - 600_000L)
                    )
                )

                db.listaCompraDao().insertItems(
                    listOf(
                        ListaCompraItemEntity(27, "Detergente en polvo", "kg", 1.0, 5, 3.50, 3.50, comprado = false, excluidoPorDespensa = false, esExtraManual = true, recetasOrigen = "Hogar", actualizadoPor = "María"),
                        ListaCompraItemEntity(30, "Papel higiénico (pack 4)", "unid", 2.0, 5, 2.65, 5.30, comprado = false, excluidoPorDespensa = false, esExtraManual = true, recetasOrigen = "Hogar", actualizadoPor = "Carlos")
                    )
                )
            }
        }
    }
}
