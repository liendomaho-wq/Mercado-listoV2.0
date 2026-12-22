package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ListaCompraItemEntity
import com.example.data.local.PasilloSupermercado
import com.example.domain.Formatters
import com.example.domain.PresupuestoMixtoCalculator
import com.example.ui.MercaoUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberTextDark
import com.example.ui.theme.AppBg
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamCard
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WhatsAppGreen

/**
 * Modo Caja • En el Supermercado fiel a la referencia UX:
 * - Cabecera Navy con estado Offline
 * - Tarjeta destacada Ámbar "Tope de Presupuesto" con barra de progreso y disponible en USD/Bs
 * - Pasillos venezolanos con checkmarks Navy y precios duales
 * - Botón verde WhatsApp para compartir en 1 toque
 * - Botón Ámbar "Finalizar Compra" + nota "100% Offline • Sin bancos ni conexión requerida"
 */
@Composable
fun ListaComprasScreen(
    uiState: MercaoUiState,
    onToggleComprado: (ListaCompraItemEntity) -> Unit,
    onCambiarCantidad: (ListaCompraItemEntity, Double) -> Unit,
    onToggleDespensa: (Int, Boolean) -> Unit,
    onFiltroPasillo: (Int?) -> Unit,
    onBusquedaChange: (String) -> Unit,
    onAgregarManualClick: () -> Unit,
    onEliminarItem: (ListaCompraItemEntity) -> Unit,
    onAbrirSustitutos: (ListaCompraItemEntity) -> Unit,
    onAbrirEscaner: () -> Unit,
    onAbrirRindeMas: () -> Unit,
    onEditarTopeCajaClick: () -> Unit,
    onEditarTasaClick: () -> Unit,
    onGuardarHistorial: () -> Unit
) {
    val context = LocalContext.current
    val caja = uiState.resumenModoCaja

    val filtrados = remember(uiState.listaCompras, uiState.filtroPasilloId, uiState.busquedaLista) {
        val q = uiState.busquedaLista.trim().lowercase()
        uiState.listaCompras.filter { item ->
            val okPasillo = uiState.filtroPasilloId == null || item.pasilloId == uiState.filtroPasilloId
            val okQuery = q.isEmpty() || item.nombre.lowercase().contains(q)
            okPasillo && okQuery
        }
    }

    val agrupadosPorPasillo = remember(filtrados) {
        PasilloSupermercado.ordenSupermercado
            .map { pasillo -> pasillo to filtrados.filter { it.pasilloId == pasillo.id } }
            .filter { it.second.isNotEmpty() }
    }

    val pctEntero = (caja.porcentajeUsado * 100).toInt().coerceAtLeast(0)
    val estadoColor = when {
        caja.excedeTope -> AlertRed
        caja.cercaDelTope -> AmberTextDark
        else -> NavyPrimary
    }

    fun compartirWhatsApp() {
        val texto = PresupuestoMixtoCalculator.generarTextoWhatsApp(
            nombreLista = "Lista ${uiState.cicloActivo.label}",
            items = uiState.listaCompras,
            tasaBcv = uiState.tasaBcv,
            codigoHogar = uiState.prefs.codigoHogarFamiliar
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Compartir lista por WhatsApp"))
    }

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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Modo Caja • En el Supermercado",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    Text("Offline", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.9f))
                    IconButton(
                        onClick = onAgregarManualClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("lista_add_manual_fab")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Agregar artículo", tint = AmberBrand)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // === TARJETA ÁMBAR "TOPE DE PRESUPUESTO" FIEL A LA REFERENCIA ===
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AmberBrand,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("modo_caja_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onEditarTopeCajaClick)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Tope de Presupuesto:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyPrimary.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${Formatters.usd(caja.topeUsd)} USD / ${Formatters.ves(caja.topeVes)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = onEditarTopeCajaClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("editar_tope_caja_button")
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Editar tope", tint = NavyPrimary)
                            }
                        }

                        // Sección blanca interior
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 6.dp, bottom = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Llevas en Carrito:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "${Formatters.usd(caja.enCarritoUsd)} USD (${Formatters.ves(caja.enCarritoVes)})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NavyPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { caja.porcentajeUsado.coerceIn(0f, 1f) },
                                        color = if (caja.excedeTope) AlertRed else AmberBrand,
                                        trackColor = InputBg,
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(9.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                    )
                                    Text(
                                        text = "$pctEntero%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = estadoColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (caja.excedeTope) Color(0xFFFDECEA) else CreamCard,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (caja.excedeTope) {
                                            "¡Te pasaste por ${Formatters.usd(kotlin.math.abs(caja.disponibleUsd))} USD / ${Formatters.ves(kotlin.math.abs(caja.disponibleVes))}!"
                                        } else {
                                            "¡Te quedan ${Formatters.usd(caja.disponibleUsd)} USD / ${Formatters.ves(caja.disponibleVes)} disponibles!"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (caja.excedeTope) AlertRed else NavyPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onEditarTasaClick),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${caja.itemsEnCarrito} de ${caja.totalItemsActivos} artículos marcados • Tasa Ref: Bs. ${Formatters.vesNumero(uiState.tasaBcv)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = "Editar",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NavyPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Accesos rápidos (Escáner / Rinde Más) + filtros de pasillo
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onAbrirEscaner,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Escáner", color = NavyPrimary, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onAbrirRindeMas,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Balance, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Rinde Más", color = FreshGreen, maxLines = 1)
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.filtroPasilloId == null,
                            onClick = { onFiltroPasillo(null) },
                            label = { Text("Todos") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = CardWhite,
                                labelColor = TextMuted
                            )
                        )
                    }
                    items(PasilloSupermercado.ordenSupermercado) { pasillo ->
                        val selected = uiState.filtroPasilloId == pasillo.id
                        FilterChip(
                            selected = selected,
                            onClick = { onFiltroPasillo(if (selected) null else pasillo.id) },
                            label = { Text(pasillo.nombreCorto, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberSoft,
                                selectedLabelColor = NavyPrimary,
                                containerColor = CardWhite,
                                labelColor = TextMuted
                            )
                        )
                    }
                }
            }

            // Pasillos reales venezolanos
            agrupadosPorPasillo.forEachIndexed { idx, (pasillo, itemsPasillo) ->
                item(key = "pasillo_${pasillo.id}") {
                    Text(
                        text = "Pasillo ${idx + 1}: ${pasillo.nombreCompleto}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                item(key = "card_${pasillo.id}") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        itemsPasillo.forEachIndexed { i, item ->
                            ListaModoCajaRow(
                                item = item,
                                tasaBcv = uiState.tasaBcv,
                                onToggleComprado = { onToggleComprado(item) },
                                onToggleDespensa = { onToggleDespensa(item.ingredienteId, !item.excluidoPorDespensa) },
                                onSustitutos = { onAbrirSustitutos(item) }
                            )
                            if (i < itemsPasillo.lastIndex) {
                                HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = 14.dp))
                            }
                        }
                    }
                }
            }

            // Tip Rinde Más fiel a la referencia
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, AmberBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onAbrirRindeMas)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = AmberBrand, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Rinde más: Empaque familiar vs. pequeño puede ahorrarte hasta 25% por kg.",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                    }
                }
            }

            // Botón Verde WhatsApp + Botón Ámbar Finalizar Compra
            item {
                Button(
                    onClick = { compartirWhatsApp() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("share_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "Compartir Lista por WhatsApp",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Texto ordenado por pasillos listo para enviar",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = onGuardarHistorial,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberBrand,
                        contentColor = NavyPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("finalizar_compra_button")
                ) {
                    Text(
                        text = "Finalizar Compra (${Formatters.usd(caja.enCarritoUsd)} USD)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Text(
                    text = "100% Offline • Sin bancos ni conexión requerida",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ListaModoCajaRow(
    item: ListaCompraItemEntity,
    tasaBcv: Double,
    onToggleComprado: () -> Unit,
    onToggleDespensa: () -> Unit,
    onSustitutos: () -> Unit
) {
    val tachado = item.comprado || item.excluidoPorDespensa

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !item.excluidoPorDespensa, onClick = onToggleComprado)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (item.comprado) NavyPrimary else if (item.excluidoPorDespensa) AmberSoft else CardWhite)
                .border(
                    1.5.dp,
                    if (item.comprado) NavyPrimary else if (item.excluidoPorDespensa) AmberBrand else BorderSubtle,
                    RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (item.comprado) {
                Icon(Icons.Rounded.Check, contentDescription = "En carrito", tint = Color.White, modifier = Modifier.size(16.dp))
            } else if (item.excluidoPorDespensa) {
                Icon(Icons.Outlined.Home, contentDescription = "En despensa", tint = AmberTextDark, modifier = Modifier.size(14.dp))
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${Formatters.cantidad(item.cantidadTotal, item.unidadBase)} ${item.nombre}",
                style = MaterialTheme.typography.titleSmall,
                color = if (tachado) TextMuted else NavyPrimary,
                textDecoration = if (tachado) TextDecoration.LineThrough else TextDecoration.None,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (item.excluidoPorDespensa) {
                Text(
                    text = "En casa • Descontado de la lista",
                    style = MaterialTheme.typography.labelSmall,
                    color = FreshGreen
                )
            }
        }
        Text(
            text = "${Formatters.usd(item.subtotalUsd)} / ${Formatters.ves(item.subtotalUsd * tasaBcv)}",
            style = MaterialTheme.typography.labelMedium,
            color = if (tachado) TextMuted else NavyPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        IconButton(onClick = onSustitutos, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Rounded.SwapHoriz, contentDescription = "Sustituto económico", tint = NavyPrimary, modifier = Modifier.size(18.dp))
        }
    }
}
