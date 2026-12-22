package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ListaCompraItemEntity
import com.example.data.local.SustitutoEntity
import com.example.domain.Formatters
import com.example.ui.MercaoUiState
import com.example.ui.components.DualPriceText
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmarilloAmbar
import com.example.ui.theme.FintechBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RojoAlerta
import com.example.ui.theme.TextoOscuro
import com.example.ui.theme.TextoSecundario

@Composable
fun SustitutosScreen(
    uiState: MercaoUiState,
    onBack: () -> Unit,
    onReemplazar: (ListaCompraItemEntity, SustitutoEntity) -> Unit
) {
    val itemOriginal = uiState.itemSustituir
        ?: uiState.listaCompras.firstOrNull { !it.excluidoPorDespensa }

    val opciones = remember(itemOriginal, uiState.sustitutos) {
        if (itemOriginal == null) emptyList()
        else {
            val especificos = uiState.sustitutos.filter { it.ingredienteOrigenId == itemOriginal.ingredienteId }
            if (especificos.isNotEmpty()) especificos
            else listOf(
                SustitutoEntity(
                    id = -1,
                    ingredienteOrigenId = itemOriginal.ingredienteId,
                    nombreSustituto = "${itemOriginal.nombre} (marca económica)",
                    unidadBase = itemOriginal.unidadBase,
                    precioUnitarioUsd = (itemOriginal.precioUnitarioUsd * 0.80).coerceAtLeast(0.25),
                    etiqueta = "Ahorra ~20%",
                    pasilloId = itemOriginal.pasilloId
                ),
                SustitutoEntity(
                    id = -2,
                    ingredienteOrigenId = itemOriginal.ingredienteId,
                    nombreSustituto = "${itemOriginal.nombre} (presentación familiar)",
                    unidadBase = itemOriginal.unidadBase,
                    precioUnitarioUsd = (itemOriginal.precioUnitarioUsd * 0.88).coerceAtLeast(0.30),
                    etiqueta = "Mejor rendimiento",
                    pasilloId = itemOriginal.pasilloId
                )
            )
        }
    }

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
                    text = "Sustitutos Inteligentes",
                    style = MaterialTheme.typography.titleLarge,
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Opciones equivalentes y económicas en anaquel",
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                )
            }
        }

        if (itemOriginal == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No hay artículos activos para sustituir", color = TextoSecundario)
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = AmarilloAmbar.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmarilloAmbar)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reemplazando:", style = MaterialTheme.typography.labelSmall, color = AmarilloAmbar)
                            Text(
                                text = "${itemOriginal.nombre} (${Formatters.cantidad(itemOriginal.cantidadTotal, itemOriginal.unidadBase)})",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextoOscuro,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DualPriceText(usd = itemOriginal.subtotalUsd, tasaBcv = uiState.tasaBcv, usdColor = AmarilloAmbar)
                    }
                }
            }

            items(opciones, key = { it.id }) { sustituto ->
                val nuevoSubtotal = sustituto.precioUnitarioUsd * itemOriginal.cantidadTotal
                val ahorro = itemOriginal.subtotalUsd - nuevoSubtotal
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (ahorro > 0.0) NeonGreen.copy(alpha = 0.5f) else GlassBorder
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sustituto.nombreSustituto,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextoOscuro,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = sustituto.etiqueta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                            DualPriceText(usd = nuevoSubtotal, tasaBcv = uiState.tasaBcv)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (ahorro > 0.01) {
                                    "Ahorras ${Formatters.usd(ahorro)} (${Formatters.ves(ahorro * uiState.tasaBcv)})"
                                } else {
                                    "Diferencia: ${Formatters.usd(kotlin.math.abs(ahorro))}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (ahorro > 0.01) NeonGreen else RojoAlerta,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = {
                                    onReemplazar(itemOriginal, sustituto)
                                    onBack()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmarilloAmbar,
                                    contentColor = com.example.ui.theme.NavyPrimary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("aplicar_sustituto_${sustituto.id}")
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Usar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
