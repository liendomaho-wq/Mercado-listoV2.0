package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Perfiles alimentarios soportados para los integrantes del hogar.
 */
enum class TipoDieta(val code: String, val label: String, val descripcionCorta: String) {
    ESTANDAR("ESTANDAR", "Estándar", "Alimentación variada"),
    SIN_GLUTEN("SIN_GLUTEN", "Sin gluten", "Sin TACC"),
    VEGANO("VEGANO", "Vegano", "Sin derivados animales"),
    SIN_LACTOSA("SIN_LACTOSA", "Sin lactosa", "Libre de lactosa");

    companion object {
        fun fromCode(code: String?): TipoDieta =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ESTANDAR
    }
}

/**
 * Ciclos de compra típicos del hogar venezolano.
 */
enum class CicloCompra(val label: String, val dias: Int, val subtitulo: String) {
    DIARIO("Diario", 1, "Compra del día"),
    SEMANAL("Semanal", 7, "7 días de menú"),
    QUINCENAL("Quincenal", 15, "Nómina (15 días)"),
    MENSUAL("Mensual", 30, "Plan de mes")
}

/**
 * Clasificación por pasillos reales de supermercado venezolano.
 */
enum class PasilloSupermercado(val id: Int, val nombreCorto: String, val nombreCompleto: String) {
    CARNICERIA(3, "Carnicería", "Carnicería/Charcutería"),
    VERDURAS(1, "Verduras", "Verduras/Hortalizas"),
    VIVERES(2, "Víveres", "Víveres"),
    LACTEOS_PAN(4, "Lácteos", "Lácteos/Sin Lactosa"),
    HIGIENE(5, "Limpieza", "Limpieza");

    companion object {
        val ordenSupermercado: List<PasilloSupermercado> = listOf(
            CARNICERIA, VERDURAS, VIVERES, LACTEOS_PAN, HIGIENE
        )

        fun fromId(id: Int): PasilloSupermercado = entries.firstOrNull { it.id == id } ?: VIVERES

        fun fromNombre(nombre: String): PasilloSupermercado {
            val n = nombre.lowercase()
            return when {
                n.contains("carn") || n.contains("charc") || n.contains("pollo") -> CARNICERIA
                n.contains("verdur") || n.contains("hortal") || n.contains("fruta") -> VERDURAS
                n.contains("lact") || n.contains("láct") || n.contains("huevo") || n.contains("queso") -> LACTEOS_PAN
                n.contains("limp") || n.contains("higien") -> HIGIENE
                else -> VIVERES
            }
        }
    }
}

/**
 * Preferencias del hogar y bandera de onboarding (persistidas 100% en local).
 */
@Entity(tableName = "preferencias_usuario")
data class PreferenciasUsuarioEntity(
    @PrimaryKey val id: Int = 1,
    val nombreHogar: String = "María",
    val comensales: Int = 4,
    val ubicacion: String = "Caracas, Venezuela",
    val onboardingCompletado: Boolean = false,
    val miembroActivo: String = "María",
    val codigoHogarFamiliar: String = "MERC-4821"
)

/**
 * Integrante del hogar con su perfil de alimentación para consolidar compras sin duplicados.
 */
@Entity(
    tableName = "integrantes_familia",
    indices = [Index("dieta")]
)
data class IntegranteFamiliaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val dieta: String = TipoDieta.ESTANDAR.code,
    val activo: Boolean = true
)

/**
 * Receta del catálogo offline (700 recetas reales cargadas desde assets/menus_catalog.json).
 */
@Entity(
    tableName = "recetas",
    indices = [
        Index("tipo"),
        Index("momento"),
        Index("nombre"),
        Index("costoPorPorcionUsd")
    ]
)
data class RecetaEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val descripcion: String,
    val tipo: String = "comida",       // "comida" | "postre"
    val momento: String = "almuerzo",  // "desayuno" | "almuerzo" | "cena" | "postre"
    val dietasCsv: String = "ESTANDAR",
    val porcionesBase: Int = 4,
    val tiempoMinutos: Int = 30,
    val costoEstimadoUsd: Double = 0.0,
    val costoPorPorcionUsd: Double = 0.0,
    val imagenKey: String = "pabellon",
    val categoria: String = "Almuerzo",
    val dificultad: String = "Fácil",
    val etiqueta: String = "Criollas",
    val pasosJson: String = "[]",
    val ingredientesJson: String = "[]"
)

/**
 * Catálogo maestro de ingredientes base del hogar con precio referencial en USD y estado en despensa.
 */
@Entity(
    tableName = "ingredientes_catalogo",
    indices = [Index("pasilloId"), Index("nombre")]
)
data class IngredienteCatalogoEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val unidadBase: String,
    val pasilloId: Int,
    val precioUnitarioUsd: Double,
    val enDespensa: Boolean = false,
    val esBasicoHogar: Boolean = false,
    val precioAnteriorUsd: Double = precioUnitarioUsd
)

/**
 * Entrada del Planificador de Menús (Día 1 al Día 15 / 30) vinculada a un integrante o dieta.
 */
@Entity(
    tableName = "plan_menu",
    foreignKeys = [
        ForeignKey(
            entity = RecetaEntity::class,
            parentColumns = ["id"],
            childColumns = ["recetaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recetaId"), Index("diaCiclo"), Index("dieta")]
)
data class PlanMenuEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val diaCiclo: Int,
    val comidaTipo: String,
    val recetaId: Int,
    val porciones: Int,
    val integranteId: Int? = null,
    val integranteNombre: String = "Hogar",
    val dieta: String = TipoDieta.ESTANDAR.code
)

/**
 * Lista de compras consolidada y persistida en SQLite/Room para consulta 100% offline.
 */
@Entity(
    tableName = "lista_compras",
    indices = [Index("pasilloId"), Index("comprado"), Index("excluidoPorDespensa")]
)
data class ListaCompraItemEntity(
    @PrimaryKey val ingredienteId: Int,
    val nombre: String,
    val unidadBase: String,
    val cantidadTotal: Double,
    val pasilloId: Int,
    val precioUnitarioUsd: Double,
    val subtotalUsd: Double,
    val comprado: Boolean = false,
    val excluidoPorDespensa: Boolean = false,
    val esExtraManual: Boolean = false,
    val recetasOrigen: String = "",
    val actualizadoPor: String = "María",
    val reemplazaANombre: String = ""
)

/**
 * Inventario de Mi Despensa & Nevera con nivel restante y alertas de vencimiento.
 */
@Entity(tableName = "despensa_inventario")
data class DespensaItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ingredienteId: Int? = null,
    val nombre: String,
    val ubicacion: String,
    val cantidadTexto: String,
    val porcentajeRestante: Int,
    val diasParaVencer: Int? = null
)

/**
 * Registro privado local de compras completadas por el usuario.
 */
@Entity(tableName = "historial_compras")
data class HistorialCompraEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val etiquetaPeriodo: String,
    val tipoCiclo: String,
    val totalUsd: Double,
    val tasaBcv: Double,
    val ahorroDespensaUsd: Double,
    val cantidadArticulos: Int,
    val fechaMillis: Long
)

/**
 * Sustitutos inteligentes locales para resolver faltantes o ahorrar en anaquel.
 */
@Entity(
    tableName = "sustitutos_emergencia",
    indices = [Index("ingredienteOrigenId")]
)
data class SustitutoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ingredienteOrigenId: Int,
    val nombreSustituto: String,
    val unidadBase: String,
    val precioUnitarioUsd: Double,
    val etiqueta: String,
    val pasilloId: Int
)

/**
 * Registro local de actividad de la lista compartida familiar.
 */
@Entity(tableName = "actividad_familiar")
data class ActividadFamiliarEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val miembro: String,
    val accion: String,
    val timestampMillis: Long
)

/**
 * Presupuesto personal del hogar por ciclo activo y tope de Modo Caja ("Tope en Mano").
 */
@Entity(tableName = "presupuesto")
data class PresupuestoEntity(
    @PrimaryKey val id: Int = 1,
    val ciclo: String = CicloCompra.QUINCENAL.name,
    val montoLimiteUsd: Double = 95.0,
    val topeCajaUsd: Double = 40.0,
    val actualizadoEn: Long = System.currentTimeMillis()
)

/**
 * Caché local persistente de la tasa referencial del BCV.
 */
@Entity(tableName = "tasas_cambio")
data class TasaCambioEntity(
    @PrimaryKey val codigo: String = "BCV_USD",
    val valorVesPorUsd: Double,
    val fuente: String,
    val fechaActualizacion: Long,
    val esManual: Boolean = false
)
