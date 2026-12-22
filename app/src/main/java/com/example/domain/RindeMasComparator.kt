package com.example.domain

import com.example.data.local.RecetaEntity
import kotlin.math.roundToLong

/**
 * Comparador "Rinde Más": evalúa costo por comida/porción y costo por unidad base ($/kg, $/L, $/unid)
 * para ayudar al hogar a elegir la opción que más rinde sin bajar calidad nutricional.
 */
object RindeMasComparator {

    data class OpcionProducto(
        val etiqueta: String,
        val precioUsd: Double,
        val cantidad: Double,
        val unidad: String
    )

    data class ResultadoUnidad(
        val opcion: OpcionProducto,
        val precioPorUnidadBaseUsd: Double,
        val esMasEconomica: Boolean,
        val ahorroPorcentualVsPeor: Int
    )

    data class RecetaRendimiento(
        val receta: RecetaEntity,
        val costoPorPorcionUsd: Double,
        val costoPorPorcionVes: Double
    )

    fun compararOpcionesProducto(opciones: List<OpcionProducto>): List<ResultadoUnidad> {
        val validas = opciones.filter { it.cantidad > 0.0 && it.precioUsd >= 0.0 }
        if (validas.isEmpty()) return emptyList()

        val costosUnitarios = validas.map { it to (it.precioUsd / it.cantidad) }
        val minCosto = costosUnitarios.minOf { it.second }
        val maxCosto = costosUnitarios.maxOf { it.second }

        return costosUnitarios.sortedBy { it.second }.map { (opcion, costoUnit) ->
            val ahorroPct = if (maxCosto > 0.0) {
                (((maxCosto - costoUnit) / maxCosto) * 100.0).roundToLong().toInt().coerceAtLeast(0)
            } else 0
            ResultadoUnidad(
                opcion = opcion,
                precioPorUnidadBaseUsd = round2(costoUnit),
                esMasEconomica = costoUnit <= minCosto + 0.0001,
                ahorroPorcentualVsPeor = ahorroPct
            )
        }
    }

    fun rankingRecetasEconomicas(
        recetas: List<RecetaEntity>,
        tasaBcv: Double,
        limite: Int = 12
    ): List<RecetaRendimiento> {
        val tasaSegura = if (tasaBcv > 0.0) tasaBcv else 1.0
        return recetas
            .map { r ->
                val porciones = r.porcionesBase.coerceAtLeast(1)
                val costoPorc = round2(r.costoEstimadoUsd / porciones)
                RecetaRendimiento(
                    receta = r,
                    costoPorPorcionUsd = costoPorc,
                    costoPorPorcionVes = round2(costoPorc * tasaSegura)
                )
            }
            .sortedBy { it.costoPorPorcionUsd }
            .take(limite)
    }

    private fun round2(valor: Double): Double = (valor * 100.0).roundToLong() / 100.0
}
