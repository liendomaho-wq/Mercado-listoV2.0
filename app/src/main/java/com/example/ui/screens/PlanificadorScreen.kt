package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlanMenuEntity
import com.example.data.local.RecetaEntity
import com.example.data.local.TipoDieta
import com.example.domain.Formatters
import com.example.ui.MercaoUiState
import com.example.ui.components.CreamTipCard
import com.example.ui.components.DietaBadge
import com.example.ui.components.DualPriceText
import com.example.ui.components.GlassCard
import com.example.ui.components.RecipeAsyncImage
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AppBg
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

/**
 * Planificador Detallado alineado con la pantalla de referencia "Plan Quincenal Detallado":
 * encabezado Azul Marino, línea de tiempo por día, tarjetas claras y ahorro de despensa en crema.
 */
@Composable
fun PlanificadorScreen(
    uiState: MercaoUiState,
    onSeleccionarDia: (Int) -> Unit,
    onAgregarComidaDiaClick: (Int) -> Unit,
    onEliminarComida: (Int) -> Unit,
    onCambiarPorciones: (Int, Int) -> Unit,
    onAbrirCocina: (RecetaEntity) -> Unit,
    onIrACatalogo: () -> Unit,
    onIrALista: () -> Unit
) {
    val dias = remember(uiState.cicloActivo) { (1..uiState.cicloActivo.dias).toList() }
    val comidasDelDia = remember(uiState.planMenu, uiState.diaSeleccionadoPlan) {
        uiState.planMenu.filter { it.diaCiclo == uiState.diaSeleccionadoPlan }
    }
    val comensales = uiState.integrantesFamilia.count { it.activo }.coerceAtLeast(uiState.prefs.comensales)
    val promedioPorComida = remember(uiState.planMenu, uiState.recetasPlanMap) {
        if (uiState.planMenu.isEmpty()) 0.0
        else {
            val total = uiState.planMenu.sumOf { entry ->
                val r = uiState.recetasPlanMap[entry.recetaId]
                if (r != null && r.porcionesBase > 0) r.costoEstimadoUsd * (entry.porciones.toDouble() / r.porcionesBase) else 0.0
            }
            total / uiState.planMenu.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBg)
    ) {
        // Header Azul Marino
        Surface(color = NavyPrimary, shadowElevation = 3.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Plan ${uiState.cicloActivo.label} (${uiState.cicloActivo.dias} días)",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$comensales comensales · ${Formatters.usd(promedioPorComida)} promedio por comida",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                    Button(
                        onClick = onIrACatalogo,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberBrand,
                            contentColor = NavyPrimary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("plan_ver_catalogo_button")
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("700 Menús", fontWeight = FontWeight.Bold)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dias) { dia ->
                        val sel = dia == uiState.diaSeleccionadoPlan
                        val tieneComidas = uiState.planMenu.any { it.diaCiclo == dia }
                        FilterChip(
                            selected = sel,
                            onClick = { onSeleccionarDia(dia) },
                            label = {
                                Text(
                                    text = if (tieneComidas) "Día $dia •" else "Día $dia",
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberBrand,
                                selectedLabelColor = NavyPrimary,
                                containerColor = Color.White.copy(alpha = 0.14f),
                                labelColor = if (tieneComidas) Color.White else Color.White.copy(alpha = 0.78f)
                            ),
                            border = null
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Resumen en línea de tiempo de los próximos días del plan
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    dias.take(4).forEach { dia ->
                        val entradasDia = uiState.planMenu.filter { it.diaCiclo == dia }
                        val esHoy = dia == uiState.diaSeleccionadoPlan
                        val costoDia = entradasDia.sumOf { entry ->
                            val r = uiState.recetasPlanMap[entry.recetaId]
                            if (r != null && r.porcionesBase > 0) r.costoEstimadoUsd * (entry.porciones.toDouble() / r.porcionesBase) else 0.0
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Indicador circular de línea de tiempo
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (esHoy) NavyPrimary else CardWhite)
                                    .then(
                                        if (!esHoy) Modifier else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (esHoy) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (entradasDia.isNotEmpty()) FreshGreen else BorderSubtle)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CardWhite,
                                border = BorderStroke(if (esHoy) 1.5.dp else 1.dp, if (esHoy) NavyPrimary else BorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSeleccionarDia(dia) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (dia == 1) "Día 1 (Hoy)" else "Día $dia",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NavyPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (esHoy) {
                                            Text(
                                                text = "✓ Seleccionado",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = FreshGreen,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    if (entradasDia.isEmpty()) {
                                        Text(
                                            text = "Sin platos asignados aún",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    } else {
                                        entradasDia.take(2).forEach { entry ->
                                            val nombreReceta = uiState.recetasPlanMap[entry.recetaId]?.nombre ?: "Receta"
                                            Text(
                                                text = "• ${entry.comidaTipo}: $nombreReceta",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${Formatters.usd(costoDia)} / ${Formatters.ves(costoDia * uiState.tasaBcv)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = FreshGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Detalle del día seleccionado
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Detalle del Día ${uiState.diaSeleccionadoPlan}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { onAgregarComidaDiaClick(uiState.diaSeleccionadoPlan) },
                        border = BorderStroke(1.dp, NavyPrimary),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Asignar", color = NavyPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (comidasDelDia.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Sin comidas para el Día ${uiState.diaSeleccionadoPlan}",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Explora las 700 recetas por perfil y asígnalas a tu plan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            Button(
                                onClick = onIrACatalogo,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberBrand,
                                    contentColor = NavyPrimary
                                ),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Explorar catálogo", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(comidasDelDia, key = { it.id }) { entrada ->
                    val receta = uiState.recetasPlanMap[entrada.recetaId]
                    PlanEntradaCard(
                        entrada = entrada,
                        receta = receta,
                        tasaBcv = uiState.tasaBcv,
                        onOpenCocina = { receta?.let(onAbrirCocina) },
                        onCambiarPorciones = { delta ->
                            onCambiarPorciones(entrada.id, (entrada.porciones + delta).coerceIn(1, 20))
                        },
                        onEliminar = { onEliminarComida(entrada.id) }
                    )
                }
            }

            // Banner crema de ahorro en despensa
            item {
                CreamTipCard(
                    titulo = if (uiState.resumenMixto.ahorroDespensaUsd > 0.0) {
                        "Ahorraste ${Formatters.usd(uiState.resumenMixto.ahorroDespensaUsd)} con tu despensa"
                    } else {
                        "Consolidación automática en 1 sola lista"
                    },
                    descripcion = "Los ingredientes repetidos entre días y perfiles se suman sin duplicarse."
                )
            }

            // Botón outlined Editar Plan / Cambiar Receta
            item {
                OutlinedButton(
                    onClick = onIrACatalogo,
                    border = BorderStroke(1.2.dp, NavyPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Editar Plan / Cambiar Receta", color = NavyPrimary, fontWeight = FontWeight.Bold)
                }
            }

            // Acceso a lista consolidada
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = FreshGreen.copy(alpha = 0.45f),
                    onClick = onIrALista
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NavySurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = NavyPrimary)
                            }
                            Column {
                                Text(
                                    text = "Ir a la lista consolidada",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${uiState.resumenModoCaja.totalItemsActivos} ingredientes únicos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                        DualPriceText(usd = uiState.resumenModoCaja.totalListaUsd, tasaBcv = uiState.tasaBcv)
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PlanEntradaCard(
    entrada: PlanMenuEntity,
    receta: RecetaEntity?,
    tasaBcv: Double,
    onOpenCocina: () -> Unit,
    onCambiarPorciones: (Int) -> Unit,
    onEliminar: () -> Unit
) {
    val dieta = TipoDieta.fromCode(entrada.dieta)
    val costoEscalado = if (receta != null && receta.porcionesBase > 0) {
        receta.costoEstimadoUsd * (entrada.porciones.toDouble() / receta.porcionesBase.toDouble())
    } else 0.0

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenCocina
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RecipeAsyncImage(
                    imageKey = receta?.imagenKey ?: "pabellon",
                    contentDescription = receta?.nombre ?: "Receta",
                    esPostre = receta?.tipo == "postre",
                    modifier = Modifier.size(66.dp),
                    cornerRadius = 12.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${entrada.comidaTipo} · ${entrada.integranteNombre}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        DietaBadge(dieta)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = receta?.nombre ?: "Receta #${entrada.recetaId}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                DualPriceText(usd = costoEscalado, tasaBcv = tasaBcv)
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onCambiarPorciones(-1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Reducir raciones", tint = NavyPrimary, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "${entrada.porciones} raciones",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { onCambiarPorciones(1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Aumentar raciones", tint = FreshGreen, modifier = Modifier.size(18.dp))
                    }
                }
                IconButton(
                    onClick = onEliminar,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Quitar del plan", tint = AlertRed)
                }
            }
        }
    }
}
