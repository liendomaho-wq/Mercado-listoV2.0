package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ListaCompraItemEntity
import com.example.domain.Formatters
import com.example.domain.PresupuestoMixtoCalculator
import com.example.ui.MercaoUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.MemberAvatar
import com.example.ui.theme.FintechBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceAlt
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextoOscuro
import com.example.ui.theme.TextoSecundario

@Composable
fun ListaFamiliarScreen(
    uiState: MercaoUiState,
    onBack: () -> Unit,
    onCambiarMiembro: (String) -> Unit,
    onToggleComprado: (ListaCompraItemEntity) -> Unit,
    onNotificar: (String) -> Unit
) {
    val context = LocalContext.current
    val miembros = if (uiState.integrantesFamilia.isNotEmpty()) {
        uiState.integrantesFamilia.map { it.nombre }
    } else listOf("María", "Carlos", "Ana")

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
                    text = "Lista Familiar",
                    style = MaterialTheme.typography.titleLarge,
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Código del hogar: ${uiState.prefs.codigoHogarFamiliar}",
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
                Text("Editando ahora como:", style = MaterialTheme.typography.labelLarge, color = TextoSecundario)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(miembros) { m ->
                        val sel = uiState.prefs.miembroActivo.equals(m, ignoreCase = true)
                        FilterChip(
                            selected = sel,
                            onClick = { onCambiarMiembro(m) },
                            label = { Text(m, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonGreen.copy(alpha = 0.2f),
                                selectedLabelColor = NeonGreen,
                                containerColor = GlassSurfaceAlt,
                                labelColor = TextoSecundario
                            )
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val txt = PresupuestoMixtoCalculator.generarTextoWhatsApp(
                            nombreLista = "Lista Familiar",
                            items = uiState.listaCompras,
                            tasaBcv = uiState.tasaBcv,
                            codigoHogar = uiState.prefs.codigoHogarFamiliar
                        )
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, txt)
                        }
                        context.startActivity(Intent.createChooser(intent, "Enviar a la familia"))
                        onNotificar("Lista lista para compartir")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.WhatsAppGreen, contentColor = androidx.compose.ui.graphics.Color.White)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Compartir por WhatsApp en 1 toque", fontWeight = FontWeight.Bold)
                }
            }

            item {
                Text("Actividad reciente", style = MaterialTheme.typography.titleMedium, color = TextoOscuro, fontWeight = FontWeight.Bold)
            }

            items(uiState.actividadFamiliar.take(6), key = { it.id }) { act ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MemberAvatar(nombre = act.miembro, sizeDp = 34)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${act.miembro} ${act.accion}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoOscuro
                            )
                            Text(
                                text = Formatters.fechaCorta(act.timestampMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextoSecundario
                            )
                        }
                    }
                }
            }

            item {
                Text("Check rápido", style = MaterialTheme.typography.titleMedium, color = TextoOscuro, fontWeight = FontWeight.Bold)
            }

            items(uiState.listaCompras.filter { !it.excluidoPorDespensa }.take(12), key = { it.ingredienteId }) { item ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onToggleComprado(item) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (item.comprado) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (item.comprado) NeonGreen else TextoSecundario
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.nombre, style = MaterialTheme.typography.titleSmall, color = TextoOscuro)
                            Text("Último cambio: ${item.actualizadoPor}", style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
                        }
                        Text(Formatters.usd(item.subtotalUsd), color = NeonGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
