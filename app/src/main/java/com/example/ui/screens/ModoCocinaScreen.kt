package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogIngredienteDto
import com.example.data.local.CatalogJsonLoader
import com.example.data.local.RecetaEntity
import com.example.domain.ConsolidacionEngine
import com.example.domain.Formatters
import com.example.ui.TimerCocinaState
import com.example.ui.components.DietaBadge
import com.example.ui.components.DualPriceText
import com.example.ui.components.GlassCard
import com.example.ui.components.RecipeAsyncImage
import com.example.ui.theme.AmarilloAmbar
import com.example.ui.theme.FintechBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceAlt
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextoOscuro
import com.example.ui.theme.TextoSecundario

/**
 * Modo Cocina compatible con las 700 recetas del catálogo offline:
 * escalador de porciones en vivo, ingredientes con costo dual y pasos con temporizador.
 */
@Composable
fun ModoCocinaScreen(
    receta: RecetaEntity?,
    ingredientes: List<CatalogIngredienteDto>,
    pasos: List<String>,
    porcionesActuales: Int,
    checkedIndices: Set<Int>,
    pasoActivoIndex: Int,
    tasaBcv: Double,
    timerState: TimerCocinaState,
    onBack: () -> Unit,
    onCambiarPorciones: (Int) -> Unit,
    onToggleIngrediente: (Int) -> Unit,
    onSeleccionarPaso: (Int, String, Int) -> Unit,
    onToggleTimerPaso: (Int, String, Int) -> Unit,
    onResetTimerPaso: (Int, String, Int) -> Unit
) {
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
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("cocina_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = androidx.compose.ui.graphics.Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = receta?.nombre ?: "Modo Cocina",
                    style = MaterialTheme.typography.titleLarge,
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = if (receta != null) "${receta.categoria} · ${receta.tiempoMinutos} min" else "Cargando receta...",
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                )
            }
        }

        if (receta == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Selecciona una receta del catálogo", color = TextoSecundario)
            }
            return@Column
        }

        val factor = porcionesActuales.toDouble() / receta.porcionesBase.coerceAtLeast(1).toDouble()
        val costoEscalado = receta.costoEstimadoUsd * factor
        val dietas = remember(receta.dietasCsv) { CatalogJsonLoader.dietasList(receta) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero image + dietas + escalador
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        RecipeAsyncImage(
                            imageKey = receta.imagenKey,
                            contentDescription = receta.nombre,
                            esPostre = receta.tipo == "postre",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                            cornerRadius = 18.dp
                        )
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                dietas.forEach { DietaBadge(it) }
                            }
                            Text(
                                text = receta.descripcion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoSecundario
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassSurfaceAlt)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onCambiarPorciones(-1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Menos porciones", tint = NeonCyan)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$porcionesActuales",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextoOscuro,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("porciones", style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
                                    }
                                    IconButton(
                                        onClick = { onCambiarPorciones(1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Más porciones", tint = NeonGreen)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    DualPriceText(usd = costoEscalado, tasaBcv = tasaBcv)
                                    Text(
                                        text = "Costo total estimado",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextoSecundario
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ingredientes
            item {
                Text(
                    text = "Ingredientes (${ingredientes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextoOscuro,
                    fontWeight = FontWeight.Bold
                )
            }

            itemsIndexed(ingredientes) { idx, ing ->
                val checked = idx in checkedIndices
                val cantEscalada = ConsolidacionEngine.escalarCantidad(
                    ing.cantidad,
                    receta.porcionesBase,
                    porcionesActuales
                )
                val subtotal = cantEscalada * ing.precioRefUsd
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (checked) NeonGreen.copy(alpha = 0.5f) else GlassBorder,
                    onClick = { onToggleIngrediente(idx) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (checked) "Listo" else "Pendiente",
                            tint = if (checked) NeonGreen else TextoSecundario,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ing.nombre,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (checked) TextoSecundario else TextoOscuro,
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${Formatters.cantidad(cantEscalada, ing.unidad)} · ${ing.pasillo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                        }
                        DualPriceText(usd = subtotal, tasaBcv = tasaBcv, crossOut = checked)
                    }
                }
            }

            // Pasos
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Preparación (${pasos.size} pasos)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextoOscuro,
                    fontWeight = FontWeight.Bold
                )
            }

            itemsIndexed(pasos) { idx, pasoTexto ->
                val isActivo = idx == pasoActivoIndex
                val isTimerEste = timerState.pasoIndex == idx
                val duracion = ((receta.tiempoMinutos * 60) / pasos.size.coerceAtLeast(1)).coerceIn(120, 1200)
                val tituloPaso = "Paso ${idx + 1}"

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isActivo) NeonCyan else GlassBorder,
                    onClick = { onSeleccionarPaso(idx, tituloPaso, duracion) }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (isActivo) NeonCyan else GlassSurfaceAlt),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isActivo) androidx.compose.ui.graphics.Color.White else TextoOscuro,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = tituloPaso,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isActivo) NeonCyan else TextoOscuro,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = pasoTexto,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoOscuro
                        )
                        if (isActivo) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassSurfaceAlt)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = AmarilloAmbar)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = Formatters.tiempoMmSs(
                                            if (isTimerEste) timerState.segundosRestantes else duracion
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AmarilloAmbar,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { onResetTimerPaso(idx, tituloPaso, duracion) },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Reiniciar temporizador", tint = TextoSecundario)
                                    }
                                    Button(
                                        onClick = { onToggleTimerPaso(idx, tituloPaso, duracion) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isTimerEste && timerState.corriendo) AmarilloAmbar else com.example.ui.theme.NavyPrimary,
                                            contentColor = if (isTimerEste && timerState.corriendo) com.example.ui.theme.NavyPrimary else androidx.compose.ui.graphics.Color.White
                                        ),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isTimerEste && timerState.corriendo) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = null
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isTimerEste && timerState.corriendo) "Pausa" else "Iniciar", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
