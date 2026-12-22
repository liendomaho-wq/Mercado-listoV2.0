package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogJsonLoader
import com.example.data.local.RecetaEntity
import com.example.domain.Formatters
import com.example.domain.RindeMasComparator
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
 * Comparador "Rinde Más": identifica la opción más económica por porción y por unidad base ($/kg, $/L, $/unid).
 */
@Composable
fun RindeMasScreen(
    recetasEconomicas: List<RecetaEntity>,
    tasaBcv: Double,
    onBack: () -> Unit,
    onAbrirReceta: (RecetaEntity) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FintechBg)
    ) {
        // Header Azul Marino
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
                    .testTag("rinde_mas_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = androidx.compose.ui.graphics.Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Comparador Rinde Más",
                    style = MaterialTheme.typography.titleLarge,
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Elige el menor costo por porción y por kg / L / unid",
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                )
            }
        }

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = com.example.ui.theme.CardWhite,
            contentColor = com.example.ui.theme.NavyPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                    height = 3.dp,
                    color = AmarilloAmbar
                )
            }
        ) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text("Por Unidad ($/kg)", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Rounded.Balance, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text("Por Comida", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        if (tabIndex == 0) {
            ComparadorUnidadContent(tasaBcv = tasaBcv)
        } else {
            val ranking = remember(recetasEconomicas, tasaBcv) {
                RindeMasComparator.rankingRecetasEconomicas(recetasEconomicas, tasaBcv, limite = 20)
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(ranking, key = { _, item -> item.receta.id }) { index, item ->
                    val esTop = index < 3
                    val dieta = CatalogJsonLoader.dietasList(item.receta).firstOrNull()
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (esTop) NeonGreen.copy(alpha = 0.55f) else GlassBorder,
                        onClick = { onAbrirReceta(item.receta) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (esTop) NeonGreen.copy(alpha = 0.2f) else GlassSurfaceAlt),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (esTop) NeonGreen else TextoSecundario,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            RecipeAsyncImage(
                                imageKey = item.receta.imagenKey,
                                contentDescription = item.receta.nombre,
                                esPostre = item.receta.tipo == "postre",
                                modifier = Modifier.size(56.dp),
                                cornerRadius = 12.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.receta.nombre,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextoOscuro,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    dieta?.let { DietaBadge(it) }
                                    Text(
                                        text = "${item.receta.porcionesBase} porc.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextoSecundario
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                DualPriceText(usd = item.costoPorPorcionUsd, tasaBcv = tasaBcv)
                                Text(
                                    text = "por porción",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextoSecundario
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparadorUnidadContent(tasaBcv: Double) {
    var unidad by remember { mutableStateOf("kg") }
    var precioA by remember { mutableStateOf("1.20") }
    var cantA by remember { mutableStateOf("0.5") }
    var precioB by remember { mutableStateOf("2.15") }
    var cantB by remember { mutableStateOf("1.0") }
    var precioC by remember { mutableStateOf("5.80") }
    var cantC by remember { mutableStateOf("3.0") }

    val opciones = remember(unidad, precioA, cantA, precioB, cantB, precioC, cantC) {
        listOf(
            RindeMasComparator.OpcionProducto("Opción A (Pequeña)", precioA.toDoubleOrNull() ?: 0.0, cantA.toDoubleOrNull() ?: 0.0, unidad),
            RindeMasComparator.OpcionProducto("Opción B (Mediana)", precioB.toDoubleOrNull() ?: 0.0, cantB.toDoubleOrNull() ?: 0.0, unidad),
            RindeMasComparator.OpcionProducto("Opción C (Familiar)", precioC.toDoubleOrNull() ?: 0.0, cantC.toDoubleOrNull() ?: 0.0, unidad)
        )
    }
    val resultados = remember(opciones) { RindeMasComparator.compararOpcionesProducto(opciones) }
    val ganadora = resultados.firstOrNull { it.esMasEconomica }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("kg", "L", "unid").forEach { u ->
                    FilterChip(
                        selected = unidad == u,
                        onClick = { unidad = u },
                        label = { Text("Por $u") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                            selectedLabelColor = NeonCyan,
                            containerColor = GlassSurfaceAlt,
                            labelColor = TextoSecundario
                        )
                    )
                }
            }
        }

        if (ganadora != null) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = com.example.ui.theme.AmberBorder,
                    containerColor = com.example.ui.theme.CreamCard
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NeonGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Mejor opción",
                                tint = NeonGreen
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RINDE MÁS: ${ganadora.opcion.etiqueta}",
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${Formatters.usd(ganadora.precioPorUnidadBaseUsd)}/$unidad · ${Formatters.ves(ganadora.precioPorUnidadBaseUsd * tasaBcv)}/$unidad",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoOscuro,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (ganadora.ahorroPorcentualVsPeor > 0) {
                                Text(
                                    text = "Ahorras ${ganadora.ahorroPorcentualVsPeor}% frente a la presentación más cara.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmarilloAmbar
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            OpcionInputCard(
                titulo = "Opción A (Pequeña)",
                unidad = unidad,
                precio = precioA,
                cantidad = cantA,
                onPrecioChange = { precioA = it.replace(",", ".") },
                onCantidadChange = { cantA = it.replace(",", ".") },
                res = resultados.firstOrNull { it.opcion.etiqueta.startsWith("Opción A") },
                tasaBcv = tasaBcv
            )
        }
        item {
            OpcionInputCard(
                titulo = "Opción B (Mediana)",
                unidad = unidad,
                precio = precioB,
                cantidad = cantB,
                onPrecioChange = { precioB = it.replace(",", ".") },
                onCantidadChange = { cantB = it.replace(",", ".") },
                res = resultados.firstOrNull { it.opcion.etiqueta.startsWith("Opción B") },
                tasaBcv = tasaBcv
            )
        }
        item {
            OpcionInputCard(
                titulo = "Opción C (Familiar)",
                unidad = unidad,
                precio = precioC,
                cantidad = cantC,
                onPrecioChange = { precioC = it.replace(",", ".") },
                onCantidadChange = { cantC = it.replace(",", ".") },
                res = resultados.firstOrNull { it.opcion.etiqueta.startsWith("Opción C") },
                tasaBcv = tasaBcv
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun OpcionInputCard(
    titulo: String,
    unidad: String,
    precio: String,
    cantidad: String,
    onPrecioChange: (String) -> Unit,
    onCantidadChange: (String) -> Unit,
    res: RindeMasComparator.ResultadoUnidad?,
    tasaBcv: Double
) {
    val winner = res?.esMasEconomica == true
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (winner) NeonGreen.copy(alpha = 0.7f) else GlassBorder
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (winner) NeonGreen else TextoOscuro,
                    fontWeight = FontWeight.Bold
                )
                if (res != null) {
                    Text(
                        text = "${Formatters.usd(res.precioPorUnidadBaseUsd)}/$unidad (${Formatters.ves(res.precioPorUnidadBaseUsd * tasaBcv)})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (winner) NeonGreen else NeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = precio,
                    onValueChange = onPrecioChange,
                    label = { Text("Precio USD") },
                    prefix = { Text("$") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextoOscuro,
                        unfocusedTextColor = TextoOscuro
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cantidad,
                    onValueChange = onCantidadChange,
                    label = { Text("Cant. ($unidad)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextoOscuro,
                        unfocusedTextColor = TextoOscuro
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
