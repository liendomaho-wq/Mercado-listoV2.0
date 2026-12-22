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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.RecetaEntity
import com.example.data.local.TipoDieta
import com.example.domain.Formatters
import com.example.ui.CatalogoFiltroState
import com.example.ui.components.GlassCard
import com.example.ui.components.RecipeAsyncImage
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberTextDark
import com.example.ui.theme.AppBg
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextMuted

/**
 * Catálogo de Menús (700 Opciones y Postres) en cuadrícula de 2 columnas fiel a la referencia UX.
 */
@Composable
fun CatalogoRecetasScreen(
    recetas: List<RecetaEntity>,
    totalConteo: Int,
    filtro: CatalogoFiltroState,
    tasaBcv: Double,
    onBack: () -> Unit,
    onTipoChange: (String?) -> Unit,
    onMomentoChange: (String?) -> Unit,
    onDietaChange: (String?) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleEconomico: () -> Unit,
    onCargarMas: () -> Unit,
    onAbrirCocina: (RecetaEntity, Int) -> Unit,
    onAsignarAlPlan: (RecetaEntity, Int) -> Unit
) {
    var porcionesFamiliares by remember { mutableIntStateOf(4) }
    var seleccionadosIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    val filasGrid = remember(recetas) { recetas.chunked(2) }
    val activeTab = when {
        filtro.tipo == "postre" -> "postres"
        filtro.momento == "desayuno" -> "desayuno"
        filtro.momento == "almuerzo" -> "almuerzo"
        filtro.momento == "cena" -> "cena"
        else -> "todos"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBg)
    ) {
        // Header Navy con buscador blanco redondeado + filtro de ahorro
        Surface(
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("catalogo_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
                OutlinedTextField(
                    value = filtro.query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            "Buscar plato, postre o ingrediente...",
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Buscar",
                            tint = TextMuted
                        )
                    },
                    trailingIcon = {
                        if (filtro.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(48.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = TextMuted
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedBorderColor = AmberBrand,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = NavyPrimary,
                        unfocusedTextColor = NavyPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("catalogo_search_input")
                )
                IconButton(
                    onClick = onToggleEconomico,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("catalogo_filter_ahorro")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Ordenar por menor costo",
                        tint = if (filtro.ordenEconomico) AmberBrand else Color.White
                    )
                }
            }
        }

        // Pestañas de momento (Todos / Desayunos / Almuerzos / Cenas / Postres) + línea ámbar activa
        Surface(
            color = CardWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val tabs = listOf(
                        Triple("todos", "Todos", ""),
                        Triple("desayuno", "Desayunos", "(100)"),
                        Triple("almuerzo", "Almuerzos", "(100)"),
                        Triple("cena", "Cenas", "(100)"),
                        Triple("postres", "Postres", "(300)")
                    )
                    items(tabs) { (key, label, sub) ->
                        val selected = activeTab == key
                        Column(
                            modifier = Modifier
                                .clickable {
                                    when (key) {
                                        "todos" -> {
                                            onTipoChange(null)
                                            onMomentoChange(null)
                                        }
                                        "postres" -> {
                                            onTipoChange("postre")
                                            onMomentoChange(null)
                                        }
                                        else -> {
                                            onTipoChange("comida")
                                            onMomentoChange(key)
                                        }
                                    }
                                }
                                .padding(top = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) NavyPrimary else TextMuted,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (sub.isNotEmpty()) {
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) AmberTextDark else TextMuted
                                )
                            } else {
                                Spacer(Modifier.height(12.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (selected) AmberBrand else Color.Transparent)
                            )
                        }
                    }
                }

                // Chips de dietas debajo de las pestañas
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(TipoDieta.entries) { dieta ->
                        val sel = filtro.dieta == dieta.code
                        FilterChip(
                            selected = sel,
                            onClick = { onDietaChange(if (sel) null else dieta.code) },
                            label = {
                                Text(
                                    text = if (dieta == TipoDieta.SIN_GLUTEN) "Sin Gluten (Sin TACC)" else dieta.label,
                                    maxLines = 1,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberSoft,
                                selectedLabelColor = NavyPrimary,
                                containerColor = CardWhite,
                                labelColor = TextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = BorderSubtle,
                                selectedBorderColor = AmberBrand
                            )
                        )
                    }
                }
            }
        }

        // Cuadrícula de 2 columnas
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtro.ordenEconomico) {
                item {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FreshGreenSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Mostrando primero las recetas más económicas por porción ($totalConteo resultados).",
                            style = MaterialTheme.typography.labelSmall,
                            color = FreshGreen,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (recetas.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalDining,
                                contentDescription = null,
                                tint = NavyPrimary.copy(alpha = 0.5f),
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Sin recetas con ese filtro", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                            Text("Prueba otra dieta o limpia la búsqueda.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            } else {
                filasGrid.forEach { par ->
                    item(key = "row_${par.joinToString("_") { it.id.toString() }}") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            par.forEach { receta ->
                                val isSel = receta.id in seleccionadosIds
                                CatalogoGridCard(
                                    receta = receta,
                                    porciones = porcionesFamiliares,
                                    tasaBcv = tasaBcv,
                                    seleccionada = isSel,
                                    onAbrirCocina = { onAbrirCocina(receta, porcionesFamiliares) },
                                    onToggleAdd = {
                                        seleccionadosIds = if (isSel) seleccionadosIds - receta.id
                                        else seleccionadosIds + receta.id
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (par.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (recetas.size < totalConteo) {
                    item {
                        OutlinedButton(
                            onClick = onCargarMas,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("catalogo_cargar_mas_button")
                        ) {
                            Text(
                                text = "Cargar más recetas (${recetas.size} de $totalConteo)",
                                color = NavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Barra inferior fija: Porciones familiares + Añadir Seleccionados
        Surface(
            color = CardWhite,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Porciones familiares:",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = { if (porcionesFamiliares > 1) porcionesFamiliares-- },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Menos porciones", tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        text = "$porcionesFamiliares porciones",
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { if (porcionesFamiliares < 20) porcionesFamiliares++ },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Más porciones", tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Button(
                    onClick = {
                        val firstSel = recetas.firstOrNull { it.id in seleccionadosIds } ?: recetas.firstOrNull()
                        if (firstSel != null) {
                            onAsignarAlPlan(firstSel, porcionesFamiliares)
                            seleccionadosIds = seleccionadosIds - firstSel.id
                        }
                    },
                    enabled = recetas.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberBrand,
                        contentColor = NavyPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("catalogo_add_selected_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (seleccionadosIds.isEmpty()) "Añadir al Plan Familiar"
                        else "Añadir Seleccionados (${seleccionadosIds.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogoGridCard(
    receta: RecetaEntity,
    porciones: Int,
    tasaBcv: Double,
    seleccionada: Boolean,
    onAbrirCocina: () -> Unit,
    onToggleAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val factor = porciones.toDouble() / receta.porcionesBase.coerceAtLeast(1).toDouble()
    val costoUsd = receta.costoEstimadoUsd * factor
    val dietaLabel = CatalogJsonLoader.dietasList(receta).firstOrNull()?.label ?: "Estándar"

    GlassCard(
        modifier = modifier.testTag("catalogo_receta_${receta.id}"),
        borderColor = if (seleccionada) AmberBrand else BorderSubtle,
        onClick = onAbrirCocina
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RecipeAsyncImage(
                imageKey = receta.imagenKey,
                contentDescription = receta.nombre,
                esPostre = receta.tipo == "postre",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp),
                cornerRadius = 14.dp
            )
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = receta.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${receta.categoria} • $dietaLabel • ${receta.tiempoMinutos} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Formatters.usd(costoUsd),
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = Formatters.ves(costoUsd * tasaBcv),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (seleccionada) FreshGreenSoft else AmberSoft,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (seleccionada) FreshGreen else AmberBorder
                        ),
                        modifier = Modifier
                            .clickable(onClick = onToggleAdd)
                            .padding(horizontal = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (seleccionada) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = "Seleccionar",
                                tint = if (seleccionada) FreshGreen else AmberTextDark,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (seleccionada) "Listo" else "Añadir",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (seleccionada) FreshGreen else AmberTextDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
