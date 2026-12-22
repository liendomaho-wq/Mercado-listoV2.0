package com.example.domain

import com.example.data.local.CatalogJsonLoader
import com.example.data.local.IngredienteCatalogoEntity
import com.example.data.local.ListaCompraItemEntity
import com.example.data.local.PasilloSupermercado
import com.example.data.local.PlanMenuEntity
import com.example.data.local.RecetaEntity
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Motor algorítmico de consolidación inteligente para MercaoListo.
 * Une ingredientes de recetas de distintos perfiles (Estándar, Sin gluten, Vegano, Sin lactosa)
 * en UNA SOLA lista sin duplicados, escala por porciones y descuenta la despensa.
 */
object ConsolidacionEngine {

    data class ResultadoConsolidacion(
        val itemsGenerados: List<ListaCompraItemEntity>,
        val ahorroDespensaUsd: Double,
        val totalRecetasAgrupadas: Int
    )

    private data class Acumulado(
        val ingredienteId: Int,
        val nombre: String,
        val unidadBase: String,
        val pasilloId: Int,
        val precioUnitarioUsd: Double,
        val enDespensa: Boolean,
        var cantidadTotal: Double = 0.0,
        val recetasOrigen: MutableSet<String> = linkedSetOf()
    )

    fun normalizarClave(nombre: String, unidad: String): String {
        val n = nombre.trim().lowercase()
            .replace("á", "a").replace("é", "e").replace("í", "i")
            .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
            .replace(Regex("\\s+"), " ")
        val u = unidad.trim().lowercase()
        return "$n|$u"
    }

    fun consolidarDesdeCatalogoJson(
        planMenu: List<PlanMenuEntity>,
        diasCiclo: Int,
        recetas: List<RecetaEntity>,
        catalogo: List<IngredienteCatalogoEntity>,
        nombresDespensaExtras: Set<String> = emptySet(),
        estadosCompradosPrevios: Map<Int, Boolean> = emptyMap(),
        miembrosPrevios: Map<Int, String> = emptyMap(),
        miembroPorDefecto: String = "María"
    ): ResultadoConsolidacion {
        val recetasMap = recetas.associateBy { it.id }
        val catalogoPorClave = catalogo.associateBy { normalizarClave(it.nombre, it.unidadBase) }
        val catalogoPorNombre = catalogo.associateBy { normalizarSoloNombre(it.nombre) }
        val despensaExtraNorm = nombresDespensaExtras.map { normalizarSoloNombre(it) }.toSet()

        val planActivo = planMenu.filter { it.diaCiclo in 1..diasCiclo }
        val acumulados = linkedMapOf<String, Acumulado>()

        for (entrada in planActivo) {
            val receta = recetasMap[entrada.recetaId] ?: continue
            val factorEscala = if (receta.porcionesBase > 0) {
                entrada.porciones.toDouble() / receta.porcionesBase.toDouble()
            } else 1.0

            val ingredientes = CatalogJsonLoader.parseIngredientes(receta)
            for (ing in ingredientes) {
                val nombreNorm = normalizarSoloNombre(ing.nombre)
                val clave = normalizarClave(ing.nombre, ing.unidad)
                val refCatalogo = catalogoPorClave[clave] ?: catalogoPorNombre[nombreNorm]

                val unidadFinal = refCatalogo?.unidadBase ?: ing.unidad
                val claveConsolidada = normalizarClave(refCatalogo?.nombre ?: ing.nombre, unidadFinal)
                val pasilloId = refCatalogo?.pasilloId ?: PasilloSupermercado.fromNombre(ing.pasillo).id
                val precioUsd = refCatalogo?.precioUnitarioUsd ?: ing.precioRefUsd
                val enDespensa = (refCatalogo?.enDespensa == true) || (nombreNorm in despensaExtraNorm)
                val stableId = refCatalogo?.id ?: idSintetico(claveConsolidada)

                val acumulado = acumulados.getOrPut(claveConsolidada) {
                    Acumulado(
                        ingredienteId = stableId,
                        nombre = refCatalogo?.nombre ?: ing.nombre.trim(),
                        unidadBase = unidadFinal,
                        pasilloId = pasilloId,
                        precioUnitarioUsd = precioUsd,
                        enDespensa = enDespensa
                    )
                }
                acumulado.cantidadTotal += ing.cantidad * factorEscala
                acumulado.recetasOrigen.add(receta.nombre)
            }
        }

        val ordenPasillo = PasilloSupermercado.ordenSupermercado.mapIndexed { idx, p -> p.id to idx }.toMap()
        var ahorroDespensa = 0.0

        val items = acumulados.values.map { acc ->
            val cantRed = redondear2Decimales(acc.cantidadTotal)
            val subtotal = redondear2Decimales(cantRed * acc.precioUnitarioUsd)
            if (acc.enDespensa) ahorroDespensa += subtotal

            val origen = acc.recetasOrigen.take(3).joinToString(", ") +
                if (acc.recetasOrigen.size > 3) " +${acc.recetasOrigen.size - 3}" else ""

            ListaCompraItemEntity(
                ingredienteId = acc.ingredienteId,
                nombre = acc.nombre,
                unidadBase = acc.unidadBase,
                cantidadTotal = cantRed,
                pasilloId = acc.pasilloId,
                precioUnitarioUsd = redondear2Decimales(acc.precioUnitarioUsd),
                subtotalUsd = subtotal,
                comprado = estadosCompradosPrevios[acc.ingredienteId] ?: false,
                excluidoPorDespensa = acc.enDespensa,
                esExtraManual = false,
                recetasOrigen = origen,
                actualizadoPor = miembrosPrevios[acc.ingredienteId] ?: miembroPorDefecto
            )
        }.sortedWith(
            compareBy<ListaCompraItemEntity> { ordenPasillo[it.pasilloId] ?: 99 }
                .thenBy { it.excluidoPorDespensa }
                .thenBy { it.comprado }
                .thenBy { it.nombre }
        )

        return ResultadoConsolidacion(
            itemsGenerados = items,
            ahorroDespensaUsd = redondear2Decimales(ahorroDespensa),
            totalRecetasAgrupadas = planActivo.size
        )
    }

    private fun normalizarSoloNombre(nombre: String): String {
        return nombre.trim().lowercase()
            .replace("á", "a").replace("é", "e").replace("í", "i")
            .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
            .replace(Regex("\\s+"), " ")
    }

    private fun idSintetico(clave: String): Int {
        return 50_000 + (abs(clave.hashCode()) % 800_000)
    }

    fun escalarCantidad(cantidadBase: Double, porcionesBase: Int, porcionesObjetivo: Int): Double {
        if (porcionesBase <= 0) return cantidadBase
        return redondear2Decimales(cantidadBase * (porcionesObjetivo.toDouble() / porcionesBase.toDouble()))
    }

    fun redondear2Decimales(valor: Double): Double = (valor * 100.0).roundToLong() / 100.0
}
