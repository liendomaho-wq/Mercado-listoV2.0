package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.TipoDieta
import com.example.domain.Formatters
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberTextDark
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamCard
import com.example.ui.theme.DietaEstandarColor
import com.example.ui.theme.DietaSinGlutenColor
import com.example.ui.theme.DietaSinLactosaColor
import com.example.ui.theme.DietaVeganoColor
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.Pasillo1Fondo
import com.example.ui.theme.Pasillo2Fondo
import com.example.ui.theme.Pasillo3Fondo
import com.example.ui.theme.Pasillo4Fondo
import com.example.ui.theme.Pasillo5Fondo
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@DrawableRes
fun imagenRecetaRes(imagenKey: String): Int = when (imagenKey) {
    "pabellon" -> R.drawable.img_pabellon_criollo
    "pollo_guisado" -> R.drawable.img_pollo_guisado
    "pastel_platano" -> R.drawable.img_pastel_platano
    "arepa_reina" -> R.drawable.img_arepa_reina
    else -> R.drawable.img_pabellon_criollo
}

fun pasilloFondoColor(pasilloId: Int): Color = when (pasilloId) {
    1 -> Pasillo1Fondo
    2 -> Pasillo2Fondo
    3 -> Pasillo3Fondo
    4 -> Pasillo4Fondo
    else -> Pasillo5Fondo
}

fun pasilloAccentColor(pasilloId: Int): Color = when (pasilloId) {
    1 -> FreshGreen
    2 -> AmberTextDark
    3 -> AlertRed
    4 -> Color(0xFF1E6FB8)
    else -> NavyPrimary
}

fun pasilloIcon(pasilloId: Int): ImageVector = when (pasilloId) {
    1 -> Icons.Rounded.Eco
    2 -> Icons.Rounded.Inventory2
    3 -> Icons.Rounded.SetMeal
    4 -> Icons.Rounded.WaterDrop
    else -> Icons.Rounded.Sanitizer
}

fun dietaColor(dieta: TipoDieta): Color = when (dieta) {
    TipoDieta.ESTANDAR -> DietaEstandarColor
    TipoDieta.SIN_GLUTEN -> DietaSinGlutenColor
    TipoDieta.VEGANO -> DietaVeganoColor
    TipoDieta.SIN_LACTOSA -> DietaSinLactosaColor
}

/**
 * Marca MercaoListo en dos tonos (Navy + Amber) fiel a las pantallas de referencia.
 */
@Composable
fun MercaoWordmark(
    modifier: Modifier = Modifier,
    darkBackground: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (darkBackground) AmberBrand else AmberSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ShoppingBasket,
                contentDescription = "MercaoListo",
                tint = NavyPrimary,
                modifier = Modifier.size(17.dp)
            )
        }
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = if (darkBackground) Color.White else NavyPrimary)) {
                    append("Mercao")
                }
                withStyle(SpanStyle(color = AmberBrand)) {
                    append("Listo")
                }
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Tarjeta blanca redondeada limpia con borde sutil y elevación ligera.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderSubtle,
    containerColor: Color = CardWhite,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp,
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}

/**
 * Banner crema con borde ámbar fiel a los avisos de ahorro y consolidación de las referencias.
 */
@Composable
fun CreamTipCard(
    titulo: String,
    descripcion: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, AmberBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = AmberBrand,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun RecipeAsyncImage(
    imageKey: String,
    contentDescription: String,
    esPostre: Boolean = false,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    val context = LocalContext.current
    val resId = imagenRecetaRes(imageKey)
    val shape = RoundedCornerShape(cornerRadius)

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(resId)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(shape)
            .background(InputBg),
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(InputBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (esPostre) Icons.Rounded.Cake else Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = NavyPrimary.copy(alpha = 0.35f),
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AmberSoft)
                    .border(1.dp, AmberBorder, shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (esPostre) Icons.Rounded.Cake else Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    )
}

@Composable
fun DietaBadge(
    dieta: TipoDieta,
    modifier: Modifier = Modifier
) {
    val color = dietaColor(dieta)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.11f))
            .border(1.dp, color.copy(alpha = 0.32f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dieta.label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun MemberAvatar(
    nombre: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 44,
    accentColor: Color? = null
) {
    val inicial = nombre.firstOrNull()?.uppercaseChar()?.toString() ?: "M"
    val color = accentColor ?: when {
        nombre.equals("Carlos", ignoreCase = true) -> FreshGreen
        nombre.equals("Ana", ignoreCase = true) -> Color(0xFF1E6FB8)
        nombre.equals("Lucas", ignoreCase = true) || nombre.equals("Luis", ignoreCase = true) -> AmberTextDark
        else -> Color(0xFF7B4EC9)
    }
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .border(1.5.dp, color.copy(alpha = 0.45f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = inicial,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Pill de Tasa Referencial diseñado para lucir nítido sobre el header Navy #1B254B.
 */
@Composable
fun BcvRatePill(
    tasaBcv: Double,
    fuente: String,
    esManual: Boolean,
    sincronizando: Boolean,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    onDarkHeader: Boolean = true
) {
    val bgColor = if (onDarkHeader) Color.White.copy(alpha = 0.12f) else InputBg
    val borderColor = if (onDarkHeader) Color.White.copy(alpha = 0.18f) else BorderSubtle
    val mainText = if (onDarkHeader) Color.White else NavyPrimary
    val subText = if (onDarkHeader) Color.White.copy(alpha = 0.78f) else TextMuted

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AmberBrand.copy(alpha = if (onDarkHeader) 0.25f else 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (esManual) Icons.Outlined.CloudOff else Icons.Rounded.Verified,
                    contentDescription = "Estado tasa referencial",
                    tint = if (onDarkHeader) AmberBrand else AmberTextDark,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tasa ref.: ${Formatters.ves(tasaBcv)} / USD",
                    style = MaterialTheme.typography.labelLarge,
                    color = mainText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = fuente,
                    style = MaterialTheme.typography.labelSmall,
                    color = subText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Editar tasa manualmente",
                    tint = mainText,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onRefresh,
                enabled = !sincronizando,
                modifier = Modifier.size(48.dp)
            ) {
                if (sincronizando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = AmberBrand,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Actualizar tasa BCV",
                        tint = if (onDarkHeader) AmberBrand else NavyPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DualPriceText(
    usd: Double,
    tasaBcv: Double,
    modifier: Modifier = Modifier,
    usdColor: Color = NavyPrimary,
    vesColor: Color = TextMuted,
    crossOut: Boolean = false
) {
    val ves = usd * tasaBcv
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = Formatters.usd(usd),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            textDecoration = if (crossOut) TextDecoration.LineThrough else TextDecoration.None,
            color = if (crossOut) TextMuted else usdColor,
            maxLines = 1
        )
        Text(
            text = Formatters.ves(ves),
            style = MaterialTheme.typography.labelSmall,
            color = if (crossOut) TextMuted.copy(alpha = 0.65f) else vesColor,
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    titulo: String,
    subtitulo: String? = null,
    accionTexto: String? = null,
    onAccionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (!subtitulo.isNullOrBlank()) {
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
        if (accionTexto != null && onAccionClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(AmberSoft)
                    .border(1.dp, AmberBorder, RoundedCornerShape(10.dp))
                    .clickable(onClick = onAccionClick)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = accionTexto,
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberTextDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PasilloColorDot(pasilloId: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(pasilloAccentColor(pasilloId))
    )
}
