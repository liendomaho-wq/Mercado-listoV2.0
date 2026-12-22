package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CicloCompra
import com.example.ui.components.CreamTipCard
import com.example.ui.components.GlassCard
import com.example.ui.components.MercaoWordmark
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberTextDark
import com.example.ui.theme.AppBg
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamCard
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextBody
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

/**
 * Guía de Usuario / Onboarding interactivo de 5 pantallas fiel a las referencias UX de MercaoListo.
 * Se muestra en la primera apertura y siempre accesible desde el botón de Ayuda o Perfil.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    nombreInicial: String,
    comensalesInicial: Int,
    cicloInicial: CicloCompra,
    tasaBcvReferencial: Double,
    onCompletar: (nombre: String, comensales: Int, ciclo: CicloCompra, presupuestoOpcionalUsd: Double?) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 5 })
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf(nombreInicial) }
    var comensales by remember { mutableIntStateOf(comensalesInicial.coerceIn(1, 16)) }
    var cicloSel by remember { mutableStateOf(cicloInicial) }
    var presupuestoTexto by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(CardWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = CardWhite
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Cabecera limpia con marca MercaoListo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MercaoWordmark(darkBackground = false)
                Text(
                    text = "Guía de Inicio Rápido",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> GuiaBienvenidaSlide()
                    1 -> GuiaPasoSlide(
                        badge = "Paso 1 de 3 · Perfiles Familiares",
                        icon = Icons.Rounded.Group,
                        accent = NavyPrimary,
                        bgAccent = Color(0xFFEEF2FB),
                        titulo = "¿Quiénes comen en casa?",
                        subtitulo = "Asigna una dieta diferente a cada integrante y deja que MercaoListo una todo en una sola lista.",
                        puntos = listOf(
                            Triple(Icons.Rounded.Check, FreshGreen, "Estándar, Sin Gluten (Sin TACC), Vegano y Sin Lactosa."),
                            Triple(Icons.Rounded.Check, FreshGreen, "Si 3 recetas usan cebolla o tomate, se suman automáticamente."),
                            Triple(Icons.Rounded.Check, FreshGreen, "Cero ingredientes repetidos y menos desperdicio.")
                        ),
                        tipTitulo = "Consolidación Automática",
                        tipTexto = "Puedes activar o pausar perfiles en cualquier momento desde Inicio o Perfil."
                    )
                    2 -> GuiaPasoSlide(
                        badge = "Paso 2 de 3 · Catálogo Offline",
                        icon = Icons.Rounded.MenuBook,
                        accent = AmberTextDark,
                        bgAccent = AmberSoft,
                        titulo = "700 Menús y Postres reales",
                        subtitulo = "Explora desayunos, almuerzos, cenas y postres con ingredientes y pasos de preparación listos sin internet.",
                        puntos = listOf(
                            Triple(Icons.Rounded.Check, FreshGreen, "Filtra por momento del día, dieta o busca por ingrediente."),
                            Triple(Icons.Rounded.Check, FreshGreen, "Ajusta las raciones familiares con [ − ] [ + ] al instante."),
                            Triple(Icons.Rounded.Check, FreshGreen, "Mira el costo estimado dual en USD ($) y Bolívares (Bs.).")
                        ),
                        tipTitulo = "Ordena por Ahorro",
                        tipTexto = "Activa el filtro de ahorro o el comparador Rinde Más para ver los platos más económicos."
                    )
                    3 -> GuiaPasoSlide(
                        badge = "Paso 3 de 3 · Despensa y Modo Caja",
                        icon = Icons.Rounded.ShoppingBasket,
                        accent = FreshGreen,
                        bgAccent = FreshGreenSoft,
                        titulo = "Control total en el supermercado",
                        subtitulo = "Descuenta lo que ya tienes en casa y vigila tu presupuesto mientras llenas el carrito, 100% offline.",
                        puntos = listOf(
                            Triple(Icons.Rounded.LocalOffer, AmberTextDark, "Mi Despensa resta automáticamente tus existencias de la lista."),
                            Triple(Icons.Rounded.CloudOff, NavyPrimary, "Modo Caja muestra Tope en Mano vs. Carrito en USD y Bs. (tasa ref.: Bs. ${String.format(java.util.Locale.US, "%.2f", tasaBcvReferencial)})."),
                            Triple(Icons.Rounded.Share, WhatsAppGreen, "Envía tu lista ordenada por pasillos por WhatsApp en 1 toque.")
                        ),
                        tipTitulo = "100% Offline y Privado",
                        tipTexto = "Todo se guarda en tu teléfono. También puedes respaldar o restaurar tus datos en JSON."
                    )
                    else -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Configura tu hogar",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Personaliza estos datos rápidos para preparar tu primer plan (puedes cambiarlos cuando quieras).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Tu nombre o familia") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyPrimary,
                                unfocusedBorderColor = BorderSubtle,
                                focusedContainerColor = AppBg,
                                unfocusedContainerColor = AppBg
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Personas en casa",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (comensales > 1) comensales-- },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Menos personas", tint = NavyPrimary)
                                    }
                                    Text(
                                        text = "$comensales",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = NavyPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { if (comensales < 16) comensales++ },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Más personas", tint = FreshGreen)
                                    }
                                }
                            }
                        }
                        Text(
                            text = "Ciclo de compra habitual:",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CicloCompra.entries.forEach { c ->
                                val selected = cicloSel == c
                                FilterChip(
                                    selected = selected,
                                    onClick = { cicloSel = c },
                                    label = {
                                        Text(
                                            c.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberSoft,
                                        selectedLabelColor = NavyPrimary,
                                        containerColor = InputBg,
                                        labelColor = TextMuted
                                    )
                                )
                            }
                        }
                        OutlinedTextField(
                            value = presupuestoTexto,
                            onValueChange = { presupuestoTexto = it.replace(",", ".") },
                            label = { Text("Presupuesto estimado USD (opcional)") },
                            prefix = { Text("$ ") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyPrimary,
                                unfocusedBorderColor = BorderSubtle,
                                focusedContainerColor = AppBg,
                                unfocusedContainerColor = AppBg
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        CreamTipCard(
                            titulo = "Tasa referencial lista",
                            descripcion = "Tienes guardada Bs. ${String.format(java.util.Locale.US, "%.2f", tasaBcvReferencial)} por USD para calcular todo sin conexión."
                        )
                    }
                }
            }

            // Indicadores de puntos + CTA Ámbar + Omitir tutorial
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(5) { idx ->
                        val active = pagerState.currentPage == idx
                        val w by animateDpAsState(targetValue = if (active) 24.dp else 8.dp, label = "dot")
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(w)
                                .clip(CircleShape)
                                .background(if (active) NavyPrimary else BorderSubtle)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (pagerState.currentPage < 4) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onCompletar(
                                nombre,
                                comensales,
                                cicloSel,
                                presupuestoTexto.toDoubleOrNull()
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberBrand,
                        contentColor = NavyPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_next_button")
                ) {
                    Text(
                        text = when (pagerState.currentPage) {
                            0 -> "Ver cómo funciona"
                            4 -> "¡Empezar ahora!"
                            else -> "Siguiente"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (pagerState.currentPage < 4) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (pagerState.currentPage < 4) {
                    TextButton(
                        onClick = {
                            onCompletar(
                                nombre,
                                comensales,
                                cicloSel,
                                presupuestoTexto.toDoubleOrNull()
                            )
                        },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = "Omitir tutorial",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextMuted
                        )
                    }
                } else {
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun GuiaBienvenidaSlide() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Collage cálido de platos criollos reales
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CreamCard)
                .border(1.dp, AmberBorder, RoundedCornerShape(18.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_pabellon_criollo),
                contentDescription = "Pabellón criollo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_arepa_reina),
                    contentDescription = "Arepas Reina Pepiada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                )
                Image(
                    painter = painterResource(R.drawable.img_pollo_guisado),
                    contentDescription = "Pollo guisado",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "¡Tu cocina y tu bolsillo en un solo lugar!",
            style = MaterialTheme.typography.headlineMedium,
            color = NavyPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CreamCard,
            border = BorderStroke(1.dp, AmberBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Nueva Versión",
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberTextDark,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "700 Menús • 100% Offline",
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureBulletRow(
                icon = Icons.Rounded.Check,
                iconTint = AmberBrand,
                titulo = "700 Menús y Postres:",
                descripcion = "Comidas normales, sin gluten, veganas y sin lactosa, organizadas para toda la familia."
            )
            FeatureBulletRow(
                icon = Icons.Rounded.Group,
                iconTint = AmberBrand,
                titulo = "Perfiles del Hogar:",
                descripcion = "Asigna la alimentación de cada integrante y une todo en una sola lista de compras."
            )
            FeatureBulletRow(
                icon = Icons.Rounded.LocalOffer,
                iconTint = AmberBrand,
                titulo = "Descuento de Despensa:",
                descripcion = "Descuenta lo que ya tienes en casa para no gastar de más."
            )
            FeatureBulletRow(
                icon = Icons.Rounded.ShoppingBasket,
                iconTint = AmberBrand,
                titulo = "Modo Caja (Tope en Mano):",
                descripcion = "Controla en vivo lo que llevas en el carrito vs tu tope de presupuesto en USD y Bs."
            )
            FeatureBulletRow(
                icon = Icons.Rounded.Share,
                iconTint = AmberBrand,
                titulo = "Compartir por WhatsApp:",
                descripcion = "Envía la lista ordenada por pasillos en un solo toque."
            )
        }
    }
}

@Composable
private fun FeatureBulletRow(
    icon: ImageVector,
    iconTint: Color,
    titulo: String,
    descripcion: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(22.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = TextBody
            )
        }
    }
}

@Composable
private fun GuiaPasoSlide(
    badge: String,
    icon: ImageVector,
    accent: Color,
    bgAccent: Color,
    titulo: String,
    subtitulo: String,
    puntos: List<Triple<ImageVector, Color, String>>,
    tipTitulo: String,
    tipTexto: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = bgAccent
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(94.dp)
                .clip(CircleShape)
                .background(bgAccent)
                .border(2.dp, accent.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = titulo,
                tint = accent,
                modifier = Modifier.size(46.dp)
            )
        }

        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineMedium,
            color = NavyPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitulo,
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted,
            textAlign = TextAlign.Center
        )

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                puntos.forEach { (ic, color, texto) ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = ic,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Text(
                            text = texto,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextBody
                        )
                    }
                }
            }
        }

        CreamTipCard(titulo = tipTitulo, descripcion = tipTexto)
    }
}
