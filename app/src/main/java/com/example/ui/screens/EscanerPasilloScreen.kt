package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.Formatters
import com.example.ui.MercaoUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmarilloAmbar
import com.example.ui.theme.FintechBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceAlt
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RojoAlerta
import com.example.ui.theme.TextoOscuro
import com.example.ui.theme.TextoSecundario

@Composable
fun EscanerPasilloScreen(
    uiState: MercaoUiState,
    onBack: () -> Unit,
    onGuardarPrecio: (ingredienteId: Int?, nombre: String, precioUsd: Double, cantidad: Double, sumarALista: Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedItem by remember { mutableStateOf(uiState.catalogo.firstOrNull { it.id == 11 } ?: uiState.catalogo.firstOrNull()) }
    var precioTexto by remember { mutableStateOf(selectedItem?.let { String.format(java.util.Locale.US, "%.2f", it.precioUnitarioUsd) } ?: "1.20") }
    var cantidad by remember { mutableDoubleStateOf(1.0) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) previewBitmap = bmp
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) cameraLauncher.launch(null)
    }

    val precioAnaquel = precioTexto.toDoubleOrNull() ?: selectedItem?.precioUnitarioUsd ?: 0.0
    val precioRef = selectedItem?.precioUnitarioUsd ?: 0.0
    val dif = precioAnaquel - precioRef

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FintechBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(com.example.ui.theme.NavyPrimary)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = androidx.compose.ui.graphics.Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Escáner de Pasillo", style = MaterialTheme.typography.titleLarge, color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
                Text("Compara el precio de anaquel en vivo", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonCyan.copy(alpha = 0.35f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap!!.asImageBitmap(),
                                contentDescription = "Foto de etiqueta",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassSurfaceAlt),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(36.dp))
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (granted) cameraLauncher.launch(null) else permissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = NeonCyan)
                            Spacer(Modifier.width(8.dp))
                            Text("Tomar foto de etiqueta", color = NeonCyan)
                        }
                    }
                }
            }

            item {
                Text("Producto:", style = MaterialTheme.typography.labelLarge, color = TextoSecundario)
                Spacer(Modifier.height(6.dp))
                uiState.catalogo.take(6).chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { ing ->
                            FilterChip(
                                selected = selectedItem?.id == ing.id,
                                onClick = {
                                    selectedItem = ing
                                    precioTexto = String.format(java.util.Locale.US, "%.2f", ing.precioUnitarioUsd)
                                },
                                label = { Text(ing.nombre, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonCyan,
                                    containerColor = GlassSurfaceAlt,
                                    labelColor = TextoSecundario
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = precioTexto,
                            onValueChange = { precioTexto = it.replace(",", ".") },
                            label = { Text("Precio visto en anaquel (USD)") },
                            prefix = { Text("$") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreen,
                                unfocusedBorderColor = GlassBorder,
                                focusedTextColor = TextoOscuro,
                                unfocusedTextColor = TextoOscuro
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Referencia guardada: ${Formatters.usd(precioRef)}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                            Text(
                                text = when {
                                    dif < -0.01 -> "${Formatters.usd(dif)} más barato"
                                    dif > 0.01 -> "+${Formatters.usd(dif)} más caro"
                                    else -> "Igual a referencia"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = when {
                                    dif < -0.01 -> NeonGreen
                                    dif > 0.01 -> RojoAlerta
                                    else -> AmarilloAmbar
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            IconButton(onClick = { if (cantidad > 1) cantidad -= 1 }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Menos", tint = NeonCyan)
                            }
                            Text("${cantidad.toInt()} unid", style = MaterialTheme.typography.titleMedium, color = TextoOscuro, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { cantidad += 1 }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Add, contentDescription = "Más", tint = NeonGreen)
                            }
                        }
                        Button(
                            onClick = {
                                onGuardarPrecio(selectedItem?.id, selectedItem?.nombre ?: "Producto", precioAnaquel, cantidad, true)
                                onBack()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmarilloAmbar, contentColor = com.example.ui.theme.NavyPrimary)
                        ) {
                            Text("Sumar al carrito (${Formatters.usd(precioAnaquel * cantidad)})", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                onGuardarPrecio(selectedItem?.id, selectedItem?.nombre ?: "Producto", precioAnaquel, cantidad, false)
                                onBack()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Solo actualizar referencia", color = NeonCyan)
                        }
                    }
                }
            }
        }
    }
}
