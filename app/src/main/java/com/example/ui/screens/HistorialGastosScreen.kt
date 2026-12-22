package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.Formatters
import com.example.ui.MercaoUiState
import com.example.ui.components.DualPriceText
import com.example.ui.components.GlassCard
import com.example.ui.theme.FintechBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextoOscuro
import com.example.ui.theme.TextoSecundario

@Composable
fun HistorialGastosScreen(
    uiState: MercaoUiState,
    onBack: () -> Unit,
    onGuardarCompraActual: () -> Unit
) {
    val totalAhorrado = uiState.historialCompras.sumOf { it.ahorroDespensaUsd }
    val maxTotal = (uiState.historialCompras.maxOfOrNull { it.totalUsd } ?: 1.0).coerceAtLeast(1.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FintechBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(com.example.ui.theme.NavyPrimary)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = androidx.compose.ui.graphics.Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Historial de Gastos",
                    style = MaterialTheme.typography.titleLarge,
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Registro personal 100% local en tu teléfono",
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonGreen.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Ahorro acumulado despensa", style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
                            Text(
                                text = Formatters.usd(totalAhorrado),
                                style = MaterialTheme.typography.headlineMedium,
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = onGuardarCompraActual,
                            colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.AmberBrand, contentColor = com.example.ui.theme.NavyPrimary),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Registrar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (uiState.historialCompras.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Evolución estimada (USD)", style = MaterialTheme.typography.titleSmall, color = TextoOscuro, fontWeight = FontWeight.Bold)
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                val data = uiState.historialCompras.takeLast(6)
                                val count = data.size.coerceAtLeast(1)
                                val barWidth = (size.width / (count * 1.8f)).coerceAtLeast(18f)
                                val spacing = (size.width - barWidth * count) / (count + 1)

                                data.forEachIndexed { idx, entry ->
                                    val barHeight = ((entry.totalUsd / maxTotal) * size.height * 0.9f).toFloat().coerceAtLeast(8f)
                                    val x = spacing + idx * (barWidth + spacing)
                                    val y = size.height - barHeight
                                    drawRoundRect(
                                        color = if (idx == data.lastIndex) NeonGreen else NeonCyan,
                                        topLeft = Offset(x, y),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                uiState.historialCompras.takeLast(6).forEach { entry ->
                                    Text(entry.etiquetaPeriodo, style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
                                }
                            }
                        }
                    }
                }
            }

            items(uiState.historialCompras.reversed(), key = { it.id }) { compra ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${compra.etiquetaPeriodo} · ${compra.tipoCiclo}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextoOscuro,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${compra.cantidadArticulos} artículos · Ahorro: ${Formatters.usd(compra.ahorroDespensaUsd)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonGreen
                            )
                        }
                        DualPriceText(usd = compra.totalUsd, tasaBcv = compra.tasaBcv)
                    }
                }
            }
        }
    }
}
