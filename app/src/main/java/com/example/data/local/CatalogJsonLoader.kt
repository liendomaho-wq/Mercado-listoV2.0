package com.example.data.local

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlin.math.roundToLong

@JsonClass(generateAdapter = true)
data class CatalogIngredienteDto(
    val nombre: String,
    val cantidad: Double,
    val unidad: String,
    val pasillo: String,
    val precioRefUsd: Double
)

@JsonClass(generateAdapter = true)
data class CatalogRecetaDto(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val momento: String,
    val dietas: List<String>,
    val porcionesBase: Int,
    val tiempoMin: Int,
    val pasos: List<String>,
    val imageKey: String,
    val ingredientes: List<CatalogIngredienteDto>
)

/**
 * Cargador rápido y seguro del catálogo offline de 700 recetas desde assets/menus_catalog.json.
 */
object CatalogJsonLoader {

    private val moshi: Moshi = Moshi.Builder().build()

    private val recetaListType = Types.newParameterizedType(
        List::class.java,
        CatalogRecetaDto::class.java
    )
    private val recetaListAdapter = moshi.adapter<List<CatalogRecetaDto>>(recetaListType)

    private val ingredienteListType = Types.newParameterizedType(
        List::class.java,
        CatalogIngredienteDto::class.java
    )
    private val ingredienteListAdapter = moshi.adapter<List<CatalogIngredienteDto>>(ingredienteListType)

    private val pasosListType = Types.newParameterizedType(
        List::class.java,
        String::class.java
    )
    private val pasosListAdapter = moshi.adapter<List<String>>(pasosListType)

    fun loadFromAssets(context: Context): List<RecetaEntity> {
        val raw = context.assets.open("menus_catalog.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val dtos = recetaListAdapter.fromJson(raw).orEmpty()
        return dtos.map { dto -> dtoToEntity(dto) }
    }

    fun dtoToEntity(dto: CatalogRecetaDto): RecetaEntity {
        val costoTotal = dto.ingredientes.sumOf { it.cantidad * it.precioRefUsd }
        val costoRed = round2(costoTotal)
        val porciones = dto.porcionesBase.coerceAtLeast(1)
        val costoPorPorcion = round2(costoRed / porciones)
        val dietasCsv = dto.dietas.joinToString(",") { it.uppercase() }.ifBlank { TipoDieta.ESTANDAR.code }
        val categoriaLabel = when (dto.momento.lowercase()) {
            "desayuno" -> "Desayuno"
            "cena" -> "Cena"
            "postre" -> "Postre"
            else -> "Almuerzo"
        }
        val dificultad = when {
            dto.tiempoMin <= 25 -> "Fácil"
            dto.tiempoMin <= 45 -> "Media"
            else -> "Especial"
        }
        val etiqueta = when {
            dto.tipo == "postre" -> "Postre"
            costoPorPorcion <= 1.25 -> "Económica"
            dto.tiempoMin <= 25 -> "Rápida"
            else -> TipoDieta.fromCode(dto.dietas.firstOrNull()).label
        }
        val descripcion = dto.ingredientes.take(4).joinToString(", ") { it.nombre }
            .let { if (it.isNotBlank()) "Con $it." else "Receta casera práctica." }

        return RecetaEntity(
            id = dto.id,
            nombre = dto.nombre,
            descripcion = descripcion,
            tipo = dto.tipo.lowercase(),
            momento = dto.momento.lowercase(),
            dietasCsv = dietasCsv,
            porcionesBase = porciones,
            tiempoMinutos = dto.tiempoMin.coerceAtLeast(5),
            costoEstimadoUsd = costoRed,
            costoPorPorcionUsd = costoPorPorcion,
            imagenKey = dto.imageKey,
            categoria = categoriaLabel,
            dificultad = dificultad,
            etiqueta = etiqueta,
            pasosJson = pasosListAdapter.toJson(dto.pasos),
            ingredientesJson = ingredienteListAdapter.toJson(dto.ingredientes)
        )
    }

    fun parseIngredientes(receta: RecetaEntity): List<CatalogIngredienteDto> {
        return runCatching {
            ingredienteListAdapter.fromJson(receta.ingredientesJson).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun parsePasos(receta: RecetaEntity): List<String> {
        return runCatching {
            pasosListAdapter.fromJson(receta.pasosJson).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun dietasList(receta: RecetaEntity): List<TipoDieta> {
        return receta.dietasCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { TipoDieta.fromCode(it) }
            .distinct()
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0
}
