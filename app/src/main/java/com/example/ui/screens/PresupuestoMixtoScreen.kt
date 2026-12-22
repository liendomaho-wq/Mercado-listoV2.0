package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.Formatters
import com.example.domain.PresupuestoMixtoCalculator
import com.example.ui.MercaoUiState
import com.example.ui.components.BcvRatePill
import com.example.ui.theme.AmarilloAmbar
import com.example.ui.theme.AmarilloCremaCard
import com.example.ui.theme.AzulMarino
import com.example.ui.theme.AzulMarinoClaro
import com.example.ui.theme.AzulMarinoOscuro
import com.example.ui.theme.VerdeCilantro
import com.example.ui.theme.VerdeCilantroOscuro
import com.example.ui.theme.VerdeCilantroSuave
import kotlin.math.abs
import kotlin.math.ceil

/**
 * Módulo E: Calculadora de Presupuesto Mixto (SOLO REFERENCIAL).
 * Herramienta personal e informativa para estimar el remanente en bolívares (VES)
 * si el usuario planea usar efectivo en USD. Sin referencias fiscales, sin impuestos
 * ni funciones de pago o intermediación.
 */
@Suppress("DEPRECATION")
@Composable
fun PresupuestoMixtoScreen(
    uiState: MercaoUiState,
    onBack: () -> Unit,
    onEfectivoUsdChange: (Double) -> Unit,
    onSincronizarBcv: () -> Unit,
    onEditarTasaClick: () -> Unit,
    onCopiaMontoBs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val resumen = uiState.resumenMixto
    val context = LocalContext.current

    var efectivoText by remember(uiState.efectivoUsdIngresado) {
        mutableStateOf(
            if (uiState.efectivoUsdIngresado == 0.0) ""
            else String.format(java.util.Locale.US, "%.2f", uiState.efectivoUsdIngresado)
        )
    }

    val sliderMax = ceil(resumen.totalEstimadoUsd.coerceAtLeast(10.0)).toFloat()
    val sliderVal = uiState.efectivoUsdIngresado.toFloat().coerceIn(0f, sliderMax)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Total estimado
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brush.verticalGradient(listOf(AzulMarinoOscuro, AzulMarino, AzulMarinoClaro)))
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = Color.White)
                        }
                        Text(
                            text = "Presupuesto Mixto (Referencial)",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VerdeCilantro,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Remanente estimado en bolívares (VES)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = Formatters.ves(resumen.remanenteEstimadoVes),
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("mixed_budget_ves_remainder")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Equiv. ref.: ${Formatters.usd(resumen.remanenteEstimadoUsd)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmarilloAmbar,
                                    fontWeight = FontWeight.Bold
                                )
                                if (resumen.sobranteEstimadoUsd > 0.0) {
                                    Text(
                                        text = "Sobrante USD: ${Formatters.usd(resumen.sobranteEstimadoUsd)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    BcvRatePill(
                        tasaBcv = uiState.tasaBcv,
                        fuente = uiState.tasaFuente,
                        esManual = uiState.tasaEsManual,
                        sincronizando = uiState.sincronizandoBcv,
                        onRefresh = onSincronizarBcv,
                        onEdit = onEditarTasaClick,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }

        // Total estimado de la lista
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Total estimado de tu lista",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${Formatters.usd(resumen.totalEstimadoUsd)} / ${Formatters.ves(resumen.totalEstimadoVes)}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = AzulMarino,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tasa referencial BCV: Bs. ${Formatters.vesNumero(resumen.tasaBcv)} / USD",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (resumen.ahorroDespensaUsd > 0.0) {
                        Surface(shape = RoundedCornerShape(8.dp), color = VerdeCilantroSuave) {
                            Text(
                                text = "Ya descontaste ${Formatters.usd(resumen.ahorroDespensaUsd)} con tu despensa",
                                style = MaterialTheme.typography.labelSmall,
                                color = VerdeCilantroOscuro,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Control interactivo: "Si uso $X en efectivo"
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AttachMoney, contentDescription = null, tint = VerdeCilantro)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Si uso $ en efectivo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AzulMarino
                        )
                    }

                    OutlinedTextField(
                        value = efectivoText,
                        onValueChange = { raw ->
                            val clean = raw.replace(",", ".")
                            efectivoText = clean
                            onEfectivoUsdChange((clean.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0))
                        },
                        label = { Text("Monto estimado en efectivo USD") },
                        prefix = { Text("$ ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mixed_budget_usd_input")
                    )

                    Slider(
                        value = sliderVal,
                        onValueChange = { value ->
                            val rounded = (value * 2).toInt() / 2.0
                            efectivoText = String.format(java.util.Locale.US, "%.2f", rounded)
                            onEfectivoUsdChange(rounded)
                        },
                        valueRange = 0f..sliderMax,
                        colors = SliderDefaults.colors(
                            thumbColor = AmarilloAmbar,
                            activeTrackColor = VerdeCilantro
                        ),
                        modifier = Modifier.testTag("mixed_budget_slider")
                    )

                    val opcionesRapidas = listOf(0.0, 5.0, 10.0, 20.0, 50.0, resumen.totalEstimadoUsd)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        opcionesRapidas.distinct().forEach { monto ->
                            val esTodo = monto == resumen.totalEstimadoUsd && monto > 0.0
                            val sel = abs(uiState.efectivoUsdIngresado - monto) < 0.01
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    onEfectivoUsdChange(monto)
                                    efectivoText = if (monto == 0.0) "" else String.format(java.util.Locale.US, "%.2f", monto)
                                },
                                label = { Text(if (esTodo) "Todo $" else "$${monto.toInt()}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AzulMarino,
                                    selectedLabelColor = AmarilloAmbar
                                )
                            )
                        }
                    }

                    // Aviso informativo claro y transparente
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmarilloCremaCard,
                        border = BorderStroke(1.dp, AmarilloAmbar.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = AzulMarino, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Cálculo exclusivamente referencial para organizar tu presupuesto personal del hogar. Los precios reales pueden variar en cada mercado.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AzulMarino
                            )
                        }
                    }
                }
            }
        }

        // Botón simple: "Copiar monto estimado en Bs."
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val texto = PresupuestoMixtoCalculator.generarTextoMontoEstimadoBs(resumen)
                        // Clipboard del sistema Android (LocalClipboardManager fue eliminado
                        // en BOMs recientes de Compose; esta API es estable en todas las versiones)
                        val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboardManager.setPrimaryClip(android.content.ClipData.newPlainText("MercaoListo", texto))
                        onCopiaMontoBs()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("copy_estimated_bs_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulMarino,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Copiar monto estimado en Bs.",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Funciona Offline sin señal en el supermercado",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
