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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogJsonLoader
import com.example.data.local.CicloCompra
import com.example.data.local.RecetaEntity
import com.example.data.local.TipoDieta
import com.example.domain.Formatters
import com.example.ui.MercaoUiState
import com.example.ui.components.BcvRatePill
import com.example.ui.components.CreamTipCard
import com.example.ui.components.DietaBadge
import com.example.ui.components.DualPriceText
import com.example.ui.components.GlassCard
import com.example.ui.components.RecipeAsyncImage
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

/**
 * Dashboard principal de MercaoListo alineado con las pantallas de referencia UX
 * (encabezado Azul Marino, tarjeta de plan en Crema/Ámbar, "Hoy en tu mesa" y acceso rápido a la lista).
 */
@Composable
fun InicioScreen(
    uiState: MercaoUiState,
    onSeleccionarCiclo: (CicloCompra) -> Unit,
    onSincronizarBcv: () -> Unit,
    onEditarTasaClick: () -> Unit,
    onEditarPresupuestoClick: () -> Unit,
    onAbrirOnboardingAyuda: () -> Unit,
    onAbrirRecetaCocina: (RecetaEntity) -> Unit,
    onAgregarAlPlanRapido: (RecetaEntity) -> Unit,
    onIrALista: () -> Unit,
    onIrAMenu: () -> Unit,
    onIrACatalogo: () -> Unit,
    onIrAPerfilesFamilia: () -> Unit,
    onIrARindeMas: () -> Unit,
    onIrACalculadoraMixta: () -> Unit
) {
    val totalListaUsd = uiState.resumenMixto.totalEstimadoUsd
    val progresoBudget = if (uiState.presupuestoLimiteUsd > 0.0) {
        (totalListaUsd / uiState.presupuestoLimiteUsd).toFloat().coerceIn(0f, 1f)
    } else 0f
    val excede = totalListaUsd > uiState.presupuestoLimiteUsd
    val personasActivas = uiState.integrantesFamilia.count { it.activo }.coerceAtLeast(uiState.prefs.comensales)
    val platosPlanificados = uiState.planMenu.size
    val metaPlatos = (uiState.cicloActivo.dias * 2).coerceAtLeast(2)
    val progresoPlan = (platosPlanificados.toFloat() / metaPlatos.toFloat()).coerceIn(0.08f, 1f)

    val entradaPrincipalDia1 = uiState.planMenu.firstOrNull { it.diaCiclo == 1 && it.comidaTipo.equals("Almuerzo", true) }
        ?: uiState.planMenu.firstOrNull { it.diaCiclo == 1 }
    val recetaPrincipal = entradaPrincipalDia1?.let { uiState.recetasPlanMap[it.recetaId] }
        ?: uiState.recetasEconomicas.firstOrNull()
    val entradaCenaDia1 = uiState.planMenu.firstOrNull { it.diaCiclo == 1 && it.comidaTipo.equals("Cena", true) }
        ?: uiState.planMenu.firstOrNull { it.id != entradaPrincipalDia1?.id }
    val recetaCena = entradaCenaDia1?.let { uiState.recetasPlanMap[it.recetaId] }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBg)
    ) {
        // Header Azul Marino estilo referencia
        Surface(color = NavyPrimary, shadowElevation = 3.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¡Hola, ${uiState.prefs.nombreHogar}!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tu hogar ($personasActivas personas)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onIrACatalogo,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("inicio_buscar_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Buscar en el catálogo",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = onAbrirOnboardingAyuda,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("inicio_ayuda_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = "Guía de inicio",
                                tint = AmberBrand
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = AmberBrand,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${uiState.prefs.ubicacion} · Tasa BCV: ${Formatters.ves(uiState.tasaBcv)}/$",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BcvRatePill(
                    tasaBcv = uiState.tasaBcv,
                    fuente = uiState.tasaFuente,
                    esManual = uiState.tasaEsManual,
                    sincronizando = uiState.sincronizandoBcv,
                    onRefresh = onSincronizarBcv,
                    onEdit = onEditarTasaClick,
                    onDarkHeader = true
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Selector de ciclo de compra
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CicloCompra.entries) { ciclo ->
                        val sel = uiState.cicloActivo == ciclo
                        FilterChip(
                            selected = sel,
                            onClick = { onSeleccionarCiclo(ciclo) },
                            label = {
                                Text(
                                    text = ciclo.label,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = CardWhite,
                                labelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = BorderSubtle,
                                selectedBorderColor = NavyPrimary
                            ),
                            modifier = Modifier.testTag("ciclo_chip_${ciclo.name.lowercase()}")
                        )
                    }
                }
            }

            // Tarjeta ¡Todo listo! Plan Activo y Presupuesto Dual (Crema/Ámbar)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CreamCard,
                    border = BorderStroke(1.2.dp, AmberBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onEditarPresupuestoClick() }
                        .testTag("presupuesto_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "¡Todo listo!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Tu Plan ${uiState.cicloActivo.label} está activo",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, AmberBorder)
                            ) {
                                Text(
                                    text = "Editar meta",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberTextDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(38.dp)) {
                                CircularProgressIndicator(
                                    progress = { progresoPlan },
                                    color = FreshGreen,
                                    trackColor = AmberBorder.copy(alpha = 0.35f),
                                    strokeWidth = 4.dp,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Menú: ${uiState.cicloActivo.dias} días · $platosPlanificados platos planificados",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                LinearProgressIndicator(
                                    progress = { progresoPlan },
                                    color = FreshGreen,
                                    trackColor = CardWhite,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }

                        HorizontalDivider(color = AmberBorder.copy(alpha = 0.55f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Presupuesto: ${Formatters.usd(uiState.presupuestoLimiteUsd)} / ${Formatters.ves(uiState.presupuestoLimiteUsd * uiState.tasaBcv)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Estimado actual: ${Formatters.usd(totalListaUsd)} (${Formatters.ves(totalListaUsd * uiState.tasaBcv)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (excede) AlertRed else FreshGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (uiState.resumenMixto.ahorroDespensaUsd > 0.0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = FreshGreenSoft
                                ) {
                                    Text(
                                        text = "-${Formatters.usd(uiState.resumenMixto.ahorroDespensaUsd)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FreshGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progresoBudget },
                            color = if (excede) AlertRed else AmberBrand,
                            trackColor = CardWhite,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            // Sección "Hoy en tu mesa (Día 1)"
            if (recetaPrincipal != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            titulo = "Hoy en tu mesa (Día 1)",
                            subtitulo = "Toca para abrir el modo cocina paso a paso",
                            accionTexto = "Ver plan",
                            onAccionClick = onIrAMenu
                        )
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RecipeAsyncImage(
                                        imageKey = recetaPrincipal.imagenKey,
                                        contentDescription = recetaPrincipal.nombre,
                                        esPostre = recetaPrincipal.tipo == "postre",
                                        modifier = Modifier.size(72.dp),
                                        cornerRadius = 12.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = recetaPrincipal.nombre,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Button(
                                            onClick = { onAbrirRecetaCocina(recetaPrincipal) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = NavyPrimary,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("inicio_cocinar_ahora_button")
                                        ) {
                                            Text(
                                                text = "Cocinar ahora",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(
                                    color = BorderSubtle,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (recetaCena != null) onAbrirRecetaCocina(recetaCena) else onIrAMenu()
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (recetaCena != null) "Cena: ${recetaCena.nombre}" else "Cena: Ver sugerencias del plan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Abrir cena",
                                        tint = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tarjeta destacada "Ir a tu Lista de Compras" (Crema + icono Ámbar)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CreamCard,
                    border = BorderStroke(1.2.dp, AmberBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onIrALista() }
                        .testTag("inicio_ir_lista_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AmberBrand),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingCart,
                                contentDescription = "Lista de compras",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ir a tu Lista de Compras",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${uiState.resumenModoCaja.totalItemsActivos} artículos · Modo Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = "${Formatters.usd(totalListaUsd)} / ${Formatters.ves(totalListaUsd * uiState.tasaBcv)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = FreshGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Abrir lista",
                            tint = NavyPrimary
                        )
                    }
                }
            }

            // Accesos rápidos 2x2
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            titulo = "700 Menús",
                            subtitulo = "4 dietas + postres",
                            icon = Icons.Rounded.MenuBook,
                            iconBg = AmberSoft,
                            iconTint = AmberTextDark,
                            onClick = onIrACatalogo,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inicio_catalogo_card")
                        )
                        QuickActionTile(
                            titulo = "Perfiles",
                            subtitulo = "$personasActivas en casa",
                            icon = Icons.Rounded.Group,
                            iconBg = NavySurface,
                            iconTint = NavyPrimary,
                            onClick = onIrAPerfilesFamilia,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inicio_perfiles_card")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            titulo = "Rinde Más",
                            subtitulo = "Menor $/kg y porc.",
                            icon = Icons.Rounded.Balance,
                            iconBg = FreshGreenSoft,
                            iconTint = FreshGreen,
                            onClick = onIrARindeMas,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inicio_rinde_mas_card")
                        )
                        QuickActionTile(
                            titulo = "Calculadora",
                            subtitulo = "USD efectivo y Bs.",
                            icon = Icons.Rounded.Calculate,
                            iconBg = NavySurface,
                            iconTint = NavyPrimary,
                            onClick = onIrACalculadoraMixta,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inicio_calculadora_card")
                        )
                    }
                }
            }

            // Recetas Económicas
            item {
                SectionHeader(
                    titulo = "Rinden más hoy",
                    subtitulo = "Menor costo por porción del catálogo offline",
                    accionTexto = "Ver 700",
                    onAccionClick = onIrACatalogo
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.recetasEconomicas.take(10), key = { it.id }) { receta ->
                        val dieta = CatalogJsonLoader.dietasList(receta).firstOrNull() ?: TipoDieta.ESTANDAR
                        GlassCard(
                            modifier = Modifier.width(214.dp),
                            onClick = { onAbrirRecetaCocina(receta) }
                        ) {
                            Column {
                                RecipeAsyncImage(
                                    imageKey = receta.imagenKey,
                                    contentDescription = receta.nombre,
                                    esPostre = receta.tipo == "postre",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(112.dp),
                                    cornerRadius = 14.dp
                                )
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    DietaBadge(dieta)
                                    Text(
                                        text = receta.nombre,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        DualPriceText(usd = receta.costoPorPorcionUsd, tasaBcv = uiState.tasaBcv)
                                        Button(
                                            onClick = { onAgregarAlPlanRapido(receta) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AmberBrand,
                                                contentColor = NavyPrimary
                                            ),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("+ Plan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                CreamTipCard(
                    titulo = "100% Offline • Sin bancos ni conexión requerida",
                    descripcion = "MercaoListo funciona completo en el supermercado. Todos tus planes y recetas quedan guardados en tu teléfono."
                )
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun QuickActionTile(
    titulo: String,
    subtitulo: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = titulo, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
