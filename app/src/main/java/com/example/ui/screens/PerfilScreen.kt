package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.Formatters
import com.example.ui.MercaoUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.MemberAvatar
import androidx.compose.material3.Surface
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.components.CreamTipCard
import com.example.ui.components.MercaoWordmark
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberTextDark
import com.example.ui.theme.AppBg
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Perfil, Perfiles Familiares, Respaldo / Restauración local JSON (SAF sin permisos),
 * y herramientas offline de MercaoListo (Nexora Systems).
 */
@Composable
fun PerfilScreen(
    uiState: MercaoUiState,
    onEditarPerfilClick: () -> Unit,
    onEditarTasaClick: () -> Unit,
    onIrAPerfilesFamilia: () -> Unit,
    onIrACatalogo: () -> Unit,
    onIrARindeMas: () -> Unit,
    onIrACalculadora: () -> Unit,
    onIrAHistorial: () -> Unit,
    onIrAFamiliar: () -> Unit,
    onIrAEscaner: () -> Unit,
    onIrASustitutos: () -> Unit,
    onIrACocina: () -> Unit,
    onAbrirAyudaOnboarding: () -> Unit,
    onExportarBackupJson: suspend () -> String,
    onImportarBackupJson: (String) -> Unit,
    onNotificar: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = onExportarBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                    onNotificar("Respaldo JSON guardado correctamente")
                } catch (_: Exception) {
                    onNotificar("No se pudo guardar el respaldo")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val raw = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        }
                    }
                    if (!raw.isNullOrBlank()) {
                        onImportarBackupJson(raw)
                    } else {
                        onNotificar("El archivo seleccionado está vacío")
                    }
                } catch (_: Exception) {
                    onNotificar("No se pudo leer el respaldo JSON")
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBg)
    ) {
        Surface(color = NavyPrimary, shadowElevation = 3.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    MercaoWordmark(darkBackground = true)
                    Text(
                        text = "Perfil, Respaldo y Herramientas",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
                IconButton(
                    onClick = onEditarPerfilClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Editar hogar", tint = AmberBrand)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MemberAvatar(
                            nombre = uiState.prefs.nombreHogar,
                            sizeDp = 54,
                            accentColor = NavyPrimary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hogar de ${uiState.prefs.nombreHogar}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${uiState.integrantesFamilia.count { it.activo }} perfiles · ${uiState.prefs.ubicacion}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            Text(
                                text = "Código familiar: ${uiState.prefs.codigoHogarFamiliar}",
                                style = MaterialTheme.typography.labelSmall,
                                color = FreshGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Acceso destacado a la Guía de Usuario Interactiva
            item {
                CreamTipCard(
                    titulo = "Guía de Inicio Rápido (5 pasos)",
                    descripcion = "Aprende cómo usar los perfiles familiares, 700 menús, tu despensa y el Modo Caja offline.",
                    modifier = Modifier
                        .clickable { onAbrirAyudaOnboarding() }
                        .testTag("perfil_guia_inicio_card")
                )
            }

            // Respaldo y Restauración local en JSON
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Respaldo Local en JSON (100% Offline)",
                            style = MaterialTheme.typography.titleSmall,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Guarda o restaura tus perfiles familiares, plan, despensa, tope en mano e historial sin internet ni permisos de galería.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { exportLauncher.launch("mercaolisto_respaldo.json") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_backup_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Respaldar", color = FreshGreen, maxLines = 1, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("import_backup_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restaurar", color = NavyPrimary, maxLines = 1, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Opciones principales
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PerfilMenuRow("Perfiles Familiares", "Estándar, Sin gluten, Vegano, Sin lactosa", Icons.Rounded.Group, AmberTextDark, AmberSoft, onIrAPerfilesFamilia)
                    PerfilMenuRow("Catálogo de 700 Menús", "Comidas y postres con filtros offline", Icons.Rounded.MenuBook, NavyPrimary, NavySurface, onIrACatalogo)
                    PerfilMenuRow("Comparador Rinde Más", "Menor costo por porción y $/kg", Icons.Rounded.Balance, FreshGreen, FreshGreenSoft, onIrARindeMas)
                    PerfilMenuRow("Tasa Referencial", "Actual: ${Formatters.ves(uiState.tasaBcv)} / USD", Icons.Rounded.CurrencyExchange, NavyPrimary, NavySurface, onEditarTasaClick)
                    PerfilMenuRow("Calculadora Mixta", "Estimación USD efectivo y Bs.", Icons.Rounded.Calculate, NavyPrimary, NavySurface, onIrACalculadora)
                    PerfilMenuRow("Historial de Gastos", "Evolución personal y ahorros", Icons.Rounded.History, FreshGreen, FreshGreenSoft, onIrAHistorial)
                    PerfilMenuRow("Lista Familiar Compartida", "Actividad local del hogar", Icons.Rounded.Group, NavyPrimary, NavySurface, onIrAFamiliar)
                    PerfilMenuRow("Escáner de Pasillo", "Compara precios en anaquel", Icons.Rounded.QrCodeScanner, AmberTextDark, AmberSoft, onIrAEscaner)
                    PerfilMenuRow("Sustitutos Económicos", "Alternativas ante faltantes", Icons.Rounded.SwapHoriz, FreshGreen, FreshGreenSoft, onIrASustitutos)
                    PerfilMenuRow("Modo Cocina", "Paso a paso con temporizador", Icons.Rounded.Restaurant, AmberTextDark, AmberSoft, onIrACocina)
                    PerfilMenuRow("Guía de MercaoListo", "Ver tutorial interactivo completo", Icons.AutoMirrored.Rounded.HelpOutline, NavyPrimary, NavySurface, onAbrirAyudaOnboarding)
                }
            }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "MercaoListo · Nexora Systems",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Planificador personal 100% offline para el hogar venezolano",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PerfilMenuRow(
    titulo: String,
    subtitulo: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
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
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(subtitulo, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted
            )
        }
    }
}
