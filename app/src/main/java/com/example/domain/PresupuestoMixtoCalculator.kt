package com.example.domain

import com.example.data.local.ListaCompraItemEntity
import com.example.data.local.PasilloSupermercado
import kotlin.math.min
import kotlin.math.roundToLong

/**
 * Calculadora de Presupuesto Mixto y Modo Caja ("Tope en Mano") SOLO REFERENCIAL.
 */
object PresupuestoMixtoCalculator {

    data class ResumenModoCaja(
        val topeUsd: Double,
        val topeVes: Double,
        val enCarritoUsd: Double,
        val enCarritoVes: Double,
        val totalListaUsd: Double,
        val totalListaVes: Double,
        val disponibleUsd: Double,
        val disponibleVes: Double,
        val porcentajeUsado: Float,
        val cercaDelTope: Boolean,
        val excedeTope: Boolean,
        val itemsEnCarrito: Int,
        val totalItemsActivos: Int
    )

    data class ResumenMixtoReferencial(
        val totalEstimadoUsd: Double,
        val totalEstimadoVes: Double,
        val efectivoUsdIngresado: Double,
        val efectivoUsdAplicado: Double,
        val sobranteEstimadoUsd: Double,
        val remanenteEstimadoUsd: Double,
        val remanenteEstimadoVes: Double,
        val tasaBcv: Double,
        val ahorroDespensaUsd: Double
    )

    fun calcularModoCaja(
        items: List<ListaCompraItemEntity>,
        topeUsd: Double,
        tasaBcv: Double
    ): ResumenModoCaja {
        val tasaSegura = if (tasaBcv > 0.0) tasaBcv else 1.0
        val topeSeguro = topeUsd.coerceAtLeast(1.0)
        val activos = items.filter { !it.excluidoPorDespensa }
        val enCarrito = activos.filter { it.comprado }
        val gastado = enCarrito.sumOf { it.subtotalUsd }
        val totalLista = activos.sumOf { it.subtotalUsd }
        val disponible = topeSeguro - gastado
        val pct = (gastado / topeSeguro).toFloat().coerceAtLeast(0f)

        return ResumenModoCaja(
            topeUsd = round2(topeSeguro),
            topeVes = round2(topeSeguro * tasaSegura),
            enCarritoUsd = round2(gastado),
            enCarritoVes = round2(gastado * tasaSegura),
            totalListaUsd = round2(totalLista),
            totalListaVes = round2(totalLista * tasaSegura),
            disponibleUsd = round2(disponible),
            disponibleVes = round2(disponible * tasaSegura),
            porcentajeUsado = pct,
            cercaDelTope = pct >= 0.85f && disponible >= 0.0,
            excedeTope = disponible < 0.0,
            itemsEnCarrito = enCarrito.size,
            totalItemsActivos = activos.size
        )
    }

    fun calcular(
        items: List<ListaCompraItemEntity>,
        tasaBcv: Double,
        efectivoUsdIngresado: Double
    ): ResumenMixtoReferencial {
        val tasaSegura = if (tasaBcv > 0.0) tasaBcv else 1.0
        val activos = items.filter { !it.excluidoPorDespensa }
        val ahorroDespensa = items.filter { it.excluidoPorDespensa }.sumOf { it.subtotalUsd }

        val totalUsd = activos.sumOf { it.subtotalUsd }
        val efectivoSanitizado = efectivoUsdIngresado.coerceAtLeast(0.0)
        val efectivoAplicado = min(efectivoSanitizado, totalUsd)
        val sobranteUsd = (efectivoSanitizado - efectivoAplicado).coerceAtLeast(0.0)
        val remanenteUsd = (totalUsd - efectivoAplicado).coerceAtLeast(0.0)

        return ResumenMixtoReferencial(
            totalEstimadoUsd = round2(totalUsd),
            totalEstimadoVes = round2(totalUsd * tasaSegura),
            efectivoUsdIngresado = round2(efectivoSanitizado),
            efectivoUsdAplicado = round2(efectivoAplicado),
            sobranteEstimadoUsd = round2(sobranteUsd),
            remanenteEstimadoUsd = round2(remanenteUsd),
            remanenteEstimadoVes = round2(remanenteUsd * tasaSegura),
            tasaBcv = round2(tasaSegura),
            ahorroDespensaUsd = round2(ahorroDespensa)
        )
    }

    fun generarTextoMontoEstimadoBs(resumen: ResumenMixtoReferencial): String {
        return buildString {
            append("MercaoListo (Estimado personal) · ")
            append("Remanente aprox.: ${Formatters.ves(resumen.remanenteEstimadoVes)} ")
            append("(Total lista: ${Formatters.usd(resumen.totalEstimadoUsd)}")
            if (resumen.efectivoUsdAplicado > 0.0) {
                append(", si uso ${Formatters.usd(resumen.efectivoUsdAplicado)} en efectivo")
            }
            append(", Tasa ref.: Bs. ${Formatters.vesNumero(resumen.tasaBcv)})")
        }
    }

    /**
     * Texto limpio formateado para WhatsApp en 1 toque, ordenado por pasillos reales de Venezuela.
     */
    fun generarTextoWhatsApp(
        nombreLista: String,
        items: List<ListaCompraItemEntity>,
        tasaBcv: Double,
        codigoHogar: String
    ): String {
        val activos = items.filter { !it.excluidoPorDespensa }
        val descontados = items.count { it.excluidoPorDespensa }
        val totalUsd = activos.sumOf { it.subtotalUsd }
        val agrupados = activos.groupBy { it.pasilloId }

        return buildString {
            appendLine("*MercaoListo — $nombreLista*")
            appendLine("Hogar: $codigoHogar · Tasa ref.: Bs. ${Formatters.vesNumero(tasaBcv)} / USD")
            if (descontados > 0) {
                appendLine("Despensa descontada: $descontados artículo(s)")
            }
            appendLine()
            PasilloSupermercado.ordenSupermercado.forEach { pasillo ->
                val list = agrupados[pasillo.id].orEmpty()
                if (list.isNotEmpty()) {
                    appendLine("*${pasillo.nombreCompleto}*")
                    list.forEach { item ->
                        val marca = if (item.comprado) "[x]" else "[ ]"
                        appendLine("$marca ${item.nombre} (${Formatters.cantidad(item.cantidadTotal, item.unidadBase)}) — ${Formatters.usd(item.subtotalUsd)} / ${Formatters.ves(item.subtotalUsd * tasaBcv)}")
                    }
                    appendLine()
                }
            }
            appendLine("*Total estimado:* ${Formatters.usd(totalUsd)} / ${Formatters.ves(totalUsd * tasaBcv)}")
            appendLine("_Calculado offline con MercaoListo · Nexora Systems_")
        }
    }

    private fun round2(valor: Double): Double = (valor * 100.0).roundToLong() / 100.0
}
