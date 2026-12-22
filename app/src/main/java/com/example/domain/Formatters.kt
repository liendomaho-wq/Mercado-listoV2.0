package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Formateadores consistentes de moneda dual (USD / VES), pesos y cronómetro.
 */
object Formatters {
    private val usSymbols = DecimalFormatSymbols(Locale.US)
    private val veSymbols = DecimalFormatSymbols(Locale.Builder().setLanguage("es").setRegion("VE").build()).apply {
        decimalSeparator = ','
        groupingSeparator = '.'
    }

    private val usdFormat = DecimalFormat("#,##0.00", usSymbols)
    private val vesFormat = DecimalFormat("#,##0.00", veSymbols)
    private val qtyFormat = DecimalFormat("0.##", usSymbols)
    private val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.Builder().setLanguage("es").setRegion("VE").build())

    fun usd(amount: Double): String = "$${usdFormat.format(amount)}"

    fun ves(amount: Double): String = "Bs. ${vesFormat.format(amount)}"

    fun vesNumero(amount: Double): String = vesFormat.format(amount)

    fun cantidad(valor: Double, unidadBase: String): String {
        return when {
            unidadBase == "kg" && valor < 1.0 && valor > 0.0 -> {
                val gramos = (valor * 1000).toInt()
                "$gramos g"
            }
            unidadBase == "L" && valor < 1.0 && valor > 0.0 -> {
                val ml = (valor * 1000).toInt()
                "$ml ml"
            }
            else -> "${qtyFormat.format(valor)} $unidadBase"
        }
    }

    fun tiempoMmSs(segundos: Int): String {
        val seguro = segundos.coerceAtLeast(0)
        val mins = seguro / 60
        val secs = seguro % 60
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    fun fechaCorta(millis: Long): String = dateFormat.format(Date(millis))
}
