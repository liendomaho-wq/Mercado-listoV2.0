package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogJsonLoader
import com.example.data.local.DespensaItemEntity
import com.example.data.local.RecetaEntity
import com.example.domain.Formatters
import com.example.ui.MercaoUiState
import com.example.ui.components.CreamTipCard
import com.example.ui.components.GlassCard
import com.example.ui.components.RecipeAsyncImage
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberTextDark
import com.example.ui.theme.AppBg
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextMuted

/**
 * Mi Despensa & Inventario fiel a la referencia UX:
 * - Cabecera Navy
 * - Buscador + botón de filtro
 * - Banner crema "¡Ahorro Estimado: $XX.XX / Bs. XXX,XX!"
 * - Secciones agrupadas con checkmarks Navy e indicador de stock de 3 segmentos
 * - Footer fijo offline + botón ámbar "+ Registrar lo que tienes en casa"
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DespensaScreen(
    uiState: MercaoUiState,
    onAgregarDespensaClick: () -> Unit,
    onActualizarPorcentaje: (Int, Int) -> Unit,
    onEliminarItem: (Int) -> Unit,
    onAbrirCocina: (RecetaEntity) -> Unit
) {
    var modoQueCocino by remember { mutableStateOf(false) }
    var filtroUbicacion by remember { mutableStateOf("Todos") }
    var query by remember { mutableStateOf("") }
    var seleccionadosAprovechar by remember {
        mutableStateOf(
            uiState.despensaInventario
                .filter { it.porcentajeRestante >= 25 }
                .map { it.nombre.trim().lowercase() }
                .toSet()
        )
    }

    val descontadosCount = uiState.listaCompras.count { it.excluidoPorDespensa }
        .coerceAtLeast(uiState.despensaInventario.count { it.porcentajeRestante >= 25 })
    val ahorroUsd = uiState.resumenMixto.ahorroDespensaUsd

    val filtrados = remember(uiState.despensaInventario, filtroUbicacion, query) {
        val q = query.trim().lowercase()
        uiState.despensaInventario.filter { item ->
            val okUb = when (filtroUbicacion) {
                "Nevera" -> item.ubicacion.equals("Nevera", ignoreCase = true)
                "Despensa" -> item.ubicacion.equals("Despensa", ignoreCase = true)
                else -> true
            }
            val okQ = q.isEmpty() || item.nombre.lowercase().contains(q)
            okUb && okQ
        }
    }

    val enCasa = remember(filtrados) { filtrados.filter { it.porcentajeRestante >= 25 && (it.diasParaVencer == null || it.diasParaVencer > 2) } }
    val porAgotar = remember(filtrados) { filtrados.filter { it.porcentajeRestante < 25 || (it.diasParaVencer != null && it.diasParaVencer <= 2) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBg)
    ) {
        // Cabecera Navy fiel a la referencia
        Surface(
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (modoQueCocino) "¿Qué cocino hoy?" else "Mi Despensa & Inventario",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.clickable { modoQueCocino = !modoQueCocino }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (modoQueCocino) Icons.Rounded.Kitchen else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AmberBrand,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (modoQueCocino) "Stock" else "Ideas",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (modoQueCocino) {
            val chipsIngredientes = remember(uiState.catalogo) { uiState.catalogo.take(12) }
            val sugerencias = remember(uiState.recetas, seleccionadosAprovechar) {
                uiState.recetas.map { receta ->
                    val reqs = CatalogJsonLoader.parseIngredientes(receta)
                    val faltantes = reqs.filter { it.nombre.trim().lowercase() !in seleccionadosAprovechar }
                    val costoFaltante = faltantes.sumOf { it.cantidad * it.precioRefUsd }
                    Triple(receta, faltantes.map { it.nombre }, costoFaltante)
                }.sortedBy { it.third }.take(20)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chipsIngredientes.forEach { ing ->
                            val key = ing.nombre.trim().lowercase()
                            val activo = key in seleccionadosAprovechar
                            FilterChip(
                                selected = activo,
                                onClick = {
                                    seleccionadosAprovechar = if (activo) seleccionadosAprovechar - key
                                    else seleccionadosAprovechar + key
                                },
                                label = { Text(ing.nombre, maxLines = 1) },
                                leadingIcon = if (activo) {
                                    { Icon(Icons.Rounded.Check, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(16.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FreshGreenSoft,
                                    selectedLabelColor = FreshGreen
                                )
                            )
                        }
                    }
                }

                items(sugerencias, key = { it.first.id }) { (receta, faltantes, costoFaltante) ->
                    val listo100 = faltantes.isEmpty() || costoFaltante < 0.1
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onAbrirCocina(receta) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RecipeAsyncImage(
                                imageKey = receta.imagenKey,
                                contentDescription = receta.nombre,
                                esPostre = receta.tipo == "postre",
                                modifier = Modifier.size(68.dp),
                                cornerRadius = 12.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(receta.nombre, style = MaterialTheme.typography.titleSmall, color = NavyPrimary, fontWeight = FontWeight.Bold, maxLines = 2)
                                Text(
                                    text = if (listo100) "¡Tienes todo en casa!" else "Faltan ${faltantes.size}: ${faltantes.take(2).joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (listo100) FreshGreen else AmberTextDark
                                )
                                Text(
                                    text = if (listo100) "Costo extra: $0.00" else "Falta aprox.: ${Formatters.usd(costoFaltante)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Buscador + botón de filtro
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardWhite)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg,
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = InputBg,
                    modifier = Modifier
                        .height(50.dp)
                        .clickable {
                            filtroUbicacion = when (filtroUbicacion) {
                                "Todos" -> "Despensa"
                                "Despensa" -> "Nevera"
                                else -> "Todos"
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.FilterList, contentDescription = "Filtrar", tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        Text(filtroUbicacion, style = MaterialTheme.typography.labelLarge, color = NavyPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Banner crema de Ahorro Estimado fiel a la referencia
                item {
                    CreamTipCard(
                        titulo = "¡Ahorro Estimado: ${Formatters.usd(ahorroUsd)} / ${Formatters.ves(ahorroUsd * uiState.tasaBcv)}!",
                        descripcion = "$descontadosCount ingredientes que ya tienes en casa fueron restados de tu lista de mercado automáticamente."
                    )
                }

                if (enCasa.isNotEmpty()) {
                    item {
                        Text(
                            text = "En Despensa y Nevera",
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            enCasa.forEachIndexed { idx, item ->
                                DespensaReferenceRow(
                                    item = item,
                                    enCasa = true,
                                    onToggleStock = {
                                        onActualizarPorcentaje(item.id, if (item.porcentajeRestante >= 25) 0 else 80)
                                    },
                                    onEliminar = { onEliminarItem(item.id) }
                                )
                                if (idx < enCasa.lastIndex) {
                                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = 14.dp))
                                }
                            }
                        }
                    }
                }

                if (porAgotar.isNotEmpty()) {
                    item {
                        Text(
                            text = "Faltantes / Por agotar",
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            porAgotar.forEachIndexed { idx, item ->
                                DespensaReferenceRow(
                                    item = item,
                                    enCasa = false,
                                    onToggleStock = {
                                        onActualizarPorcentaje(item.id, 80)
                                    },
                                    onEliminar = { onEliminarItem(item.id) }
                                )
                                if (idx < porAgotar.lastIndex) {
                                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = 14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pie fijo fiel a la referencia: etiqueta offline + botón ámbar "+ Registrar lo que tienes en casa"
        Surface(
            color = CardWhite,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = AmberTextDark, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Descuento automático en lista de mercado activo • 100% Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary
                    )
                }
                Button(
                    onClick = onAgregarDespensaClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberBrand,
                        contentColor = NavyPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("despensa_add_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Registrar lo que tienes en casa",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DespensaReferenceRow(
    item: DespensaItemEntity,
    enCasa: Boolean,
    onToggleStock: () -> Unit,
    onEliminar: () -> Unit
) {
    val urgente = item.diasParaVencer != null && item.diasParaVencer <= 2
    val segmentosLlenos = when {
        item.porcentajeRestante >= 70 -> 3
        item.porcentajeRestante >= 35 -> 2
        item.porcentajeRestante >= 10 -> 1
        else -> 0
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleStock)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (enCasa) NavyPrimary else CardWhite)
                .border(1.5.dp, if (enCasa) NavyPrimary else BorderSubtle, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (enCasa) {
                Icon(Icons.Rounded.Check, contentDescription = "En casa", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.nombre,
                style = MaterialTheme.typography.titleSmall,
                color = NavyPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when {
                    urgente && item.diasParaVencer == 1 -> "Por vencer mañana • Consumir pronto"
                    urgente -> "Por vencer en ${item.diasParaVencer} días • Consumir pronto"
                    item.porcentajeRestante < 25 -> "Falta • Agregar a compras"
                    else -> "En casa • Descontado de la lista"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    urgente -> AlertRed
                    item.porcentajeRestante < 25 -> AlertRed
                    else -> FreshGreen
                }
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = item.cantidadTexto,
                style = MaterialTheme.typography.labelLarge,
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (i < segmentosLlenos) NavyPrimary.copy(alpha = 0.7f) else BorderSubtle)
                    )
                }
            }
        }
        IconButton(onClick = onEliminar, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar", tint = TextMuted, modifier = Modifier.size(18.dp))
        }
    }
}
