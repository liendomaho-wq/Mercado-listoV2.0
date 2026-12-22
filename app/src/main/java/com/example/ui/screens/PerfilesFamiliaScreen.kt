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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.IntegranteFamiliaEntity
import com.example.data.local.PlanMenuEntity
import com.example.data.local.TipoDieta
import com.example.ui.components.CreamTipCard
import com.example.ui.components.GlassCard
import com.example.ui.components.MercaoWordmark
import com.example.ui.components.dietaColor
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AppBg
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextMuted

/**
 * Perfiles Familiares en cuadrícula 2x2 fiel a la referencia UX:
 * - Cabecera Navy con marca MercaoListo
 * - Tarjetas 2x2 por integrante con avatar circular pastel, dieta y conteo de menús activos
 * - Tarjeta "[+] Añadir Integrante"
 * - Banner crema "Consolidación Automática"
 * - Barra inferior con botón ámbar "Continuar al Catálogo de Menús →"
 */
@Composable
fun PerfilesFamiliaScreen(
    integrantes: List<IntegranteFamiliaEntity>,
    planMenu: List<PlanMenuEntity> = emptyList(),
    onBack: () -> Unit,
    onAgregar: (String, TipoDieta) -> Unit,
    onActualizar: (Int, String, TipoDieta, Boolean) -> Unit,
    onEliminar: (Int) -> Unit,
    onContinuarCatalogo: () -> Unit = onBack
) {
    var showNuevoDialog by remember { mutableStateOf(false) }
    var editarItem by remember { mutableStateOf<IntegranteFamiliaEntity?>(null) }

    val perfilesActivos = integrantes.count { it.activo }
    val filas = remember(integrantes) {
        val slots: List<IntegranteFamiliaEntity?> = integrantes + listOf(null)
        slots.chunked(2)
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
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    MercaoWordmark(darkBackground = true)
                    Text(
                        text = "Perfiles Familiares",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                IconButton(
                    onClick = { showNuevoDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("agregar_integrante_header")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Añadir integrante",
                        tint = AmberBrand
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "¿Quiénes comen en casa? • Crea tu grupo familiar",
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Grid 2x2 de perfiles + tarjeta Añadir Integrante
            filas.forEach { pair ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { slot ->
                            if (slot != null) {
                                val menusActivos = planMenu.count {
                                    it.integranteId == slot.id || it.integranteNombre.equals(slot.nombre, ignoreCase = true)
                                }
                                PerfilGridCard(
                                    miembro = slot,
                                    menusActivos = menusActivos,
                                    onClick = { editarItem = slot },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                AnadirIntegranteCard(
                                    onClick = { showNuevoDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                CreamTipCard(
                    titulo = "Consolidación Automática",
                    descripcion = "Combinamos las necesidades de todos en una sola lista de compras por pasillo, evitando ingredientes repetidos y desperdicio."
                )
            }
        }

        // Barra inferior fija fiel a la referencia
        Surface(
            color = CardWhite,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "$perfilesActivos perfiles activos • ${planMenu.size} platos planificados",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Medium
                )
                Button(
                    onClick = onContinuarCatalogo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberBrand,
                        contentColor = NavyPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("continuar_catalogo_button")
                ) {
                    Text(
                        text = "Continuar al Catálogo de Menús",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showNuevoDialog) {
        IntegranteDialog(
            titulo = "Nuevo integrante",
            nombreInicial = "",
            dietaInicial = TipoDieta.ESTANDAR,
            onDismiss = { showNuevoDialog = false },
            onGuardar = { nombre, dieta ->
                onAgregar(nombre, dieta)
                showNuevoDialog = false
            }
        )
    }

    val target = editarItem
    if (target != null) {
        IntegranteDialog(
            titulo = "Editar perfil",
            nombreInicial = target.nombre,
            dietaInicial = TipoDieta.fromCode(target.dieta),
            onDismiss = { editarItem = null },
            onEliminar = {
                onEliminar(target.id)
                editarItem = null
            },
            onGuardar = { nombre, dieta ->
                onActualizar(target.id, nombre, dieta, target.activo)
                editarItem = null
            }
        )
    }
}

@Composable
private fun PerfilGridCard(
    miembro: IntegranteFamiliaEntity,
    menusActivos: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dieta = TipoDieta.fromCode(miembro.dieta)
    val accent = dietaColor(dieta)
    val inicial = miembro.nombre.firstOrNull()?.uppercaseChar()?.toString() ?: "F"

    GlassCard(
        modifier = modifier,
        borderColor = if (miembro.activo) BorderSubtle else BorderSubtle.copy(alpha = 0.6f),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f))
                    .border(2.dp, accent.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inicial,
                    style = MaterialTheme.typography.headlineSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = miembro.nombre,
                style = MaterialTheme.typography.titleMedium,
                color = NavyPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${dieta.label} (${dieta.descripcionCorta})",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(InputBg)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = FreshGreen,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "$menusActivos menús activos",
                    style = MaterialTheme.typography.labelSmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AnadirIntegranteCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(176.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(1.5.dp, NavyPrimary.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("agregar_integrante_card"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(InputBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Añadir integrante",
                    tint = NavyPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = "Añadir Integrante",
                style = MaterialTheme.typography.titleSmall,
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun IntegranteDialog(
    titulo: String,
    nombreInicial: String,
    dietaInicial: TipoDieta,
    onDismiss: () -> Unit,
    onEliminar: (() -> Unit)? = null,
    onGuardar: (String, TipoDieta) -> Unit
) {
    var nombre by remember { mutableStateOf(nombreInicial) }
    var dietaSel by remember { mutableStateOf(dietaInicial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(titulo, color = NavyPrimary, fontWeight = FontWeight.Bold)
                if (onEliminar != null) {
                    IconButton(onClick = onEliminar, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar perfil",
                            tint = Color(0xFFC0392B)
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del integrante") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Tipo de alimentación:",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyPrimary
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TipoDieta.entries.forEach { dieta ->
                        val color = dietaColor(dieta)
                        FilterChip(
                            selected = dietaSel == dieta,
                            onClick = { dietaSel = dieta },
                            label = {
                                Text(
                                    "${dieta.label} · ${dieta.descripcionCorta}",
                                    fontWeight = if (dietaSel == dieta) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.14f),
                                selectedLabelColor = color,
                                containerColor = InputBg,
                                labelColor = NavyPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (nombre.isNotBlank()) onGuardar(nombre, dietaSel) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBrand, contentColor = NavyPrimary)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) }
        }
    )
}
