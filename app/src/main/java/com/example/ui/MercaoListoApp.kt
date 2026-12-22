package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.IntegranteFamiliaEntity
import com.example.data.local.PasilloSupermercado
import com.example.data.local.RecetaEntity
import com.example.data.local.TipoDieta
import com.example.ui.screens.CatalogoRecetasScreen
import com.example.ui.screens.DespensaScreen
import com.example.ui.screens.EscanerPasilloScreen
import com.example.ui.screens.HistorialGastosScreen
import com.example.ui.screens.InicioScreen
import com.example.ui.screens.ListaComprasScreen
import com.example.ui.screens.ListaFamiliarScreen
import com.example.ui.screens.ModoCocinaScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PerfilesFamiliaScreen
import com.example.ui.screens.PerfilScreen
import com.example.ui.screens.PlanificadorScreen
import com.example.ui.screens.PresupuestoMixtoScreen
import com.example.ui.screens.RindeMasScreen
import com.example.ui.screens.SustitutosScreen
import com.example.ui.theme.AmberBrand
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AppBg
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

enum class MercaoTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    INICIO("inicio", "Inicio", Icons.Rounded.Home, Icons.Outlined.Home),
    MENU("menu", "Menú", Icons.Rounded.RestaurantMenu, Icons.Outlined.RestaurantMenu),
    LISTA("lista", "Lista", Icons.Rounded.ListAlt, Icons.Outlined.ListAlt),
    DESPENSA("despensa", "Despensa", Icons.Rounded.Kitchen, Icons.Outlined.Kitchen),
    PERFIL("perfil", "Perfil", Icons.Rounded.Person, Icons.Outlined.Person)
}

object MercaoRoutes {
    const val CATALOGO = "catalogo"
    const val PERFILES_FAMILIA = "perfiles_familia"
    const val RINDE_MAS = "rinde_mas"
    const val COCINA = "cocina"
    const val MIXTO = "mixto"
    const val ESCANER = "escaner"
    const val FAMILIAR = "familiar"
    const val HISTORIAL = "historial"
    const val SUSTITUTOS = "sustitutos"
}

@Composable
fun MercaoListoApp(viewModel: MercaoListoViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val catalogoFiltrado by viewModel.catalogoFiltrado.collectAsStateWithLifecycle()
    val catalogoTotalConteo by viewModel.catalogoTotalConteo.collectAsStateWithLifecycle()
    val catalogoFiltro by viewModel.catalogoFiltro.collectAsStateWithLifecycle()
    val recetaCocina by viewModel.recetaActivaCocina.collectAsStateWithLifecycle()
    val pasos by viewModel.pasosRecetaActiva.collectAsStateWithLifecycle()
    val ingredientesReceta by viewModel.ingredientesRecetaActiva.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()

    if (!uiState.cargando && !uiState.prefs.onboardingCompletado) {
        OnboardingScreen(
            nombreInicial = uiState.prefs.nombreHogar,
            comensalesInicial = uiState.prefs.comensales,
            cicloInicial = uiState.cicloActivo,
            tasaBcvReferencial = uiState.tasaBcv,
            onCompletar = { nombre, comensales, ciclo, presupuesto ->
                viewModel.completarOnboarding(nombre, comensales, ciclo, presupuesto)
            }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomNav = MercaoTab.entries.any { it.route == currentRoute }

    val snackbarHostState = remember { SnackbarHostState() }

    var showTasaDialog by remember { mutableStateOf(false) }
    var showPresupuestoDialog by remember { mutableStateOf(false) }
    var showTopeCajaDialog by remember { mutableStateOf(false) }
    var showPerfilDialog by remember { mutableStateOf(false) }
    var showAddManualDialog by remember { mutableStateOf(false) }
    var showAddDespensaDialog by remember { mutableStateOf(false) }
    var diaAsignarDialog by remember { mutableStateOf<Int?>(null) }
    var recetaAsignarDesdeCatalogo by remember { mutableStateOf<Pair<RecetaEntity, Int>?>(null) }

    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
        }
    }

    fun navigateTab(tab: MercaoTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = AppBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && showBottomNav) {
                    NavigationBar(containerColor = CardWhite, tonalElevation = 4.dp) {
                        MercaoTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = AmberSoft,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && showBottomNav) {
                    NavigationRail(containerColor = CardWhite) {
                        MercaoTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = AmberSoft,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = MercaoTab.INICIO.route
                    ) {
                        composable(MercaoTab.INICIO.route) {
                            InicioScreen(
                                uiState = uiState,
                                onSeleccionarCiclo = viewModel::seleccionarCiclo,
                                onSincronizarBcv = viewModel::sincronizarTasaBcv,
                                onEditarTasaClick = { showTasaDialog = true },
                                onEditarPresupuestoClick = { showPresupuestoDialog = true },
                                onAbrirOnboardingAyuda = viewModel::reabrirOnboarding,
                                onAbrirRecetaCocina = { receta ->
                                    viewModel.abrirRecetaEnCocina(receta)
                                    navController.navigate(MercaoRoutes.COCINA)
                                },
                                onAgregarAlPlanRapido = { receta ->
                                    viewModel.agregarRecetaAlPlan(
                                        dia = uiState.diaSeleccionadoPlan,
                                        comidaTipo = receta.categoria,
                                        recetaId = receta.id,
                                        porciones = receta.porcionesBase,
                                        dieta = receta.dietasCsv.substringBefore(",")
                                    )
                                },
                                onIrALista = { navigateTab(MercaoTab.LISTA) },
                                onIrAMenu = { navigateTab(MercaoTab.MENU) },
                                onIrACatalogo = { navController.navigate(MercaoRoutes.CATALOGO) },
                                onIrAPerfilesFamilia = { navController.navigate(MercaoRoutes.PERFILES_FAMILIA) },
                                onIrARindeMas = { navController.navigate(MercaoRoutes.RINDE_MAS) },
                                onIrACalculadoraMixta = { navController.navigate(MercaoRoutes.MIXTO) }
                            )
                        }

                        composable(MercaoTab.MENU.route) {
                            PlanificadorScreen(
                                uiState = uiState,
                                onSeleccionarDia = viewModel::seleccionarDiaPlan,
                                onAgregarComidaDiaClick = { dia -> diaAsignarDialog = dia },
                                onEliminarComida = viewModel::eliminarDelPlan,
                                onCambiarPorciones = viewModel::actualizarPorcionesPlan,
                                onAbrirCocina = { receta ->
                                    viewModel.abrirRecetaEnCocina(receta)
                                    navController.navigate(MercaoRoutes.COCINA)
                                },
                                onIrACatalogo = { navController.navigate(MercaoRoutes.CATALOGO) },
                                onIrALista = { navigateTab(MercaoTab.LISTA) }
                            )
                        }

                        composable(MercaoTab.LISTA.route) {
                            ListaComprasScreen(
                                uiState = uiState,
                                onToggleComprado = viewModel::toggleItemComprado,
                                onCambiarCantidad = viewModel::cambiarCantidadItem,
                                onToggleDespensa = viewModel::toggleEnDespensa,
                                onFiltroPasillo = viewModel::setFiltroPasillo,
                                onBusquedaChange = viewModel::setBusquedaLista,
                                onAgregarManualClick = { showAddManualDialog = true },
                                onEliminarItem = viewModel::eliminarItemLista,
                                onAbrirSustitutos = { item ->
                                    viewModel.abrirSustitutosPara(item)
                                    navController.navigate(MercaoRoutes.SUSTITUTOS)
                                },
                                onAbrirEscaner = { navController.navigate(MercaoRoutes.ESCANER) },
                                onAbrirRindeMas = { navController.navigate(MercaoRoutes.RINDE_MAS) },
                                onEditarTopeCajaClick = { showTopeCajaDialog = true },
                                onEditarTasaClick = { showTasaDialog = true },
                                onGuardarHistorial = viewModel::registrarCompraEnHistorial
                            )
                        }

                        composable(MercaoTab.DESPENSA.route) {
                            DespensaScreen(
                                uiState = uiState,
                                onAgregarDespensaClick = { showAddDespensaDialog = true },
                                onActualizarPorcentaje = viewModel::actualizarPorcentajeDespensa,
                                onEliminarItem = viewModel::eliminarItemDespensa,
                                onAbrirCocina = { receta ->
                                    viewModel.abrirRecetaEnCocina(receta)
                                    navController.navigate(MercaoRoutes.COCINA)
                                }
                            )
                        }

                        composable(MercaoTab.PERFIL.route) {
                            PerfilScreen(
                                uiState = uiState,
                                onEditarPerfilClick = { showPerfilDialog = true },
                                onEditarTasaClick = { showTasaDialog = true },
                                onIrAPerfilesFamilia = { navController.navigate(MercaoRoutes.PERFILES_FAMILIA) },
                                onIrACatalogo = { navController.navigate(MercaoRoutes.CATALOGO) },
                                onIrARindeMas = { navController.navigate(MercaoRoutes.RINDE_MAS) },
                                onIrACalculadora = { navController.navigate(MercaoRoutes.MIXTO) },
                                onIrAHistorial = { navController.navigate(MercaoRoutes.HISTORIAL) },
                                onIrAFamiliar = { navController.navigate(MercaoRoutes.FAMILIAR) },
                                onIrAEscaner = { navController.navigate(MercaoRoutes.ESCANER) },
                                onIrASustitutos = { navController.navigate(MercaoRoutes.SUSTITUTOS) },
                                onIrACocina = { navController.navigate(MercaoRoutes.COCINA) },
                                onAbrirAyudaOnboarding = viewModel::reabrirOnboarding,
                                onExportarBackupJson = viewModel::exportarBackupJson,
                                onImportarBackupJson = viewModel::importarBackupJson,
                                onNotificar = viewModel::notificarMensaje
                            )
                        }

                        composable(MercaoRoutes.CATALOGO) {
                            CatalogoRecetasScreen(
                                recetas = catalogoFiltrado,
                                totalConteo = catalogoTotalConteo,
                                filtro = catalogoFiltro,
                                tasaBcv = uiState.tasaBcv,
                                onBack = { navController.popBackStack() },
                                onTipoChange = viewModel::setCatalogoTipo,
                                onMomentoChange = viewModel::setCatalogoMomento,
                                onDietaChange = viewModel::setCatalogoDieta,
                                onQueryChange = viewModel::setCatalogoQuery,
                                onToggleEconomico = viewModel::toggleCatalogoOrdenEconomico,
                                onCargarMas = viewModel::cargarMasRecetas,
                                onAbrirCocina = { receta, porciones ->
                                    viewModel.abrirRecetaEnCocina(receta, porciones)
                                    navController.navigate(MercaoRoutes.COCINA)
                                },
                                onAsignarAlPlan = { receta, porciones ->
                                    recetaAsignarDesdeCatalogo = receta to porciones
                                }
                            )
                        }

                        composable(MercaoRoutes.PERFILES_FAMILIA) {
                            PerfilesFamiliaScreen(
                                integrantes = uiState.integrantesFamilia,
                                planMenu = uiState.planMenu,
                                onBack = { navController.popBackStack() },
                                onContinuarCatalogo = { navController.navigate(MercaoRoutes.CATALOGO) },
                                onAgregar = viewModel::agregarIntegrante,
                                onActualizar = viewModel::actualizarIntegrante,
                                onEliminar = viewModel::eliminarIntegrante
                            )
                        }

                        composable(MercaoRoutes.RINDE_MAS) {
                            RindeMasScreen(
                                recetasEconomicas = uiState.recetasEconomicas,
                                tasaBcv = uiState.tasaBcv,
                                onBack = { navController.popBackStack() },
                                onAbrirReceta = { receta ->
                                    viewModel.abrirRecetaEnCocina(receta)
                                    navController.navigate(MercaoRoutes.COCINA)
                                }
                            )
                        }

                        composable(MercaoRoutes.COCINA) {
                            ModoCocinaScreen(
                                receta = recetaCocina,
                                ingredientes = ingredientesReceta,
                                pasos = pasos,
                                porcionesActuales = uiState.porcionesCocina,
                                checkedIndices = uiState.ingredientesCocinaCheck,
                                pasoActivoIndex = uiState.pasoActivoOrden,
                                tasaBcv = uiState.tasaBcv,
                                timerState = timerState,
                                onBack = { navController.popBackStack() },
                                onCambiarPorciones = viewModel::cambiarPorcionesCocina,
                                onToggleIngrediente = viewModel::toggleIngredienteCocina,
                                onSeleccionarPaso = viewModel::seleccionarPasoCocina,
                                onToggleTimerPaso = viewModel::toggleTimerPaso,
                                onResetTimerPaso = viewModel::resetTimerPaso
                            )
                        }

                        composable(MercaoRoutes.MIXTO) {
                            PresupuestoMixtoScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onEfectivoUsdChange = viewModel::actualizarEfectivoUsd,
                                onSincronizarBcv = viewModel::sincronizarTasaBcv,
                                onEditarTasaClick = { showTasaDialog = true },
                                onCopiaMontoBs = viewModel::notificarCopiaMontoBs
                            )
                        }

                        composable(MercaoRoutes.ESCANER) {
                            EscanerPasilloScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onGuardarPrecio = viewModel::guardarPrecioEscaneado
                            )
                        }

                        composable(MercaoRoutes.FAMILIAR) {
                            ListaFamiliarScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onCambiarMiembro = viewModel::cambiarMiembroActivo,
                                onToggleComprado = viewModel::toggleItemComprado,
                                onNotificar = viewModel::notificarMensaje
                            )
                        }

                        composable(MercaoRoutes.HISTORIAL) {
                            HistorialGastosScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onGuardarCompraActual = viewModel::registrarCompraEnHistorial
                            )
                        }

                        composable(MercaoRoutes.SUSTITUTOS) {
                            SustitutosScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onReemplazar = viewModel::aplicarSustituto
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTasaDialog) {
        EditarNumeroDialog(
            titulo = "Tasa Referencial",
            subtitulo = "Se guarda en tu teléfono para calcular en USD y Bs. sin internet.",
            valorInicial = String.format(java.util.Locale.US, "%.2f", uiState.tasaBcv),
            prefijo = "Bs. ",
            onDismiss = { showTasaDialog = false },
            onConfirm = { valor ->
                viewModel.guardarTasaManual(valor)
                showTasaDialog = false
            }
        )
    }

    if (showPresupuestoDialog) {
        EditarNumeroDialog(
            titulo = "Presupuesto ${uiState.cicloActivo.label}",
            subtitulo = "Define tu meta estimada en USD para este ciclo.",
            valorInicial = String.format(java.util.Locale.US, "%.2f", uiState.presupuestoLimiteUsd),
            prefijo = "$ ",
            onDismiss = { showPresupuestoDialog = false },
            onConfirm = { valor ->
                viewModel.guardarPresupuestoUsd(valor)
                showPresupuestoDialog = false
            }
        )
    }

    if (showTopeCajaDialog) {
        EditarNumeroDialog(
            titulo = "Tope en Mano (Modo Caja)",
            subtitulo = "Ingresa cuánto tienes disponible para esta compra. Te avisaremos al acercarte o pasarte.",
            valorInicial = String.format(java.util.Locale.US, "%.2f", uiState.topeCajaUsd),
            prefijo = "$ ",
            onDismiss = { showTopeCajaDialog = false },
            onConfirm = { valor ->
                viewModel.guardarTopeCajaUsd(valor)
                showTopeCajaDialog = false
            }
        )
    }

    if (showPerfilDialog) {
        EditarPerfilDialog(
            nombreInicial = uiState.prefs.nombreHogar,
            comensalesInicial = uiState.prefs.comensales,
            ubicacionInicial = uiState.prefs.ubicacion,
            onDismiss = { showPerfilDialog = false },
            onConfirm = { nombre, com, ub ->
                viewModel.actualizarPreferenciasHogar(nombre, com, ub)
                showPerfilDialog = false
            }
        )
    }

    if (showAddManualDialog) {
        AgregarProductoManualDialog(
            onDismiss = { showAddManualDialog = false },
            onAgregar = { nombre, cant, unidad, pasilloId, precio ->
                viewModel.agregarProductoManual(nombre, cant, unidad, pasilloId, precio)
                showAddManualDialog = false
            }
        )
    }

    if (showAddDespensaDialog) {
        AgregarDespensaDialog(
            onDismiss = { showAddDespensaDialog = false },
            onAgregar = { nombre, ub, cant, pct, dias ->
                viewModel.agregarItemDespensa(nombre, ub, cant, pct, dias)
                showAddDespensaDialog = false
            }
        )
    }

    val diaObjetivo = diaAsignarDialog
    if (diaObjetivo != null) {
        AsignarRecetaDialog(
            dia = diaObjetivo,
            recetas = uiState.recetas.take(15),
            integrantes = uiState.integrantesFamilia,
            onDismiss = { diaAsignarDialog = null },
            onConfirm = { tipo, receta, integrante ->
                viewModel.agregarRecetaAlPlan(
                    dia = diaObjetivo,
                    comidaTipo = tipo,
                    recetaId = receta.id,
                    porciones = receta.porcionesBase,
                    integranteId = integrante?.id,
                    integranteNombre = integrante?.nombre ?: "Hogar",
                    dieta = integrante?.dieta ?: receta.dietasCsv.substringBefore(",")
                )
                diaAsignarDialog = null
            }
        )
    }

    val asignarPair = recetaAsignarDesdeCatalogo
    if (asignarPair != null) {
        AsignarIntegranteDialog(
            receta = asignarPair.first,
            porciones = asignarPair.second,
            diaInicial = uiState.diaSeleccionadoPlan,
            diasCiclo = uiState.cicloActivo.dias,
            integrantes = uiState.integrantesFamilia,
            onDismiss = { recetaAsignarDesdeCatalogo = null },
            onConfirm = { dia, tipo, integrante ->
                viewModel.agregarRecetaAlPlan(
                    dia = dia,
                    comidaTipo = tipo,
                    recetaId = asignarPair.first.id,
                    porciones = asignarPair.second,
                    integranteId = integrante?.id,
                    integranteNombre = integrante?.nombre ?: "Hogar",
                    dieta = integrante?.dieta ?: asignarPair.first.dietasCsv.substringBefore(",")
                )
                recetaAsignarDesdeCatalogo = null
            }
        )
    }
}

@Composable
private fun EditarNumeroDialog(
    titulo: String,
    subtitulo: String,
    valorInicial: String,
    prefijo: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var texto by remember { mutableStateOf(valorInicial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text(titulo, color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it.replace(",", ".") },
                    prefix = { Text(prefijo) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { texto.toDoubleOrNull()?.takeIf { it > 0.0 }?.let(onConfirm) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBrand, contentColor = NavyPrimary)
            ) { Text("Guardar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) } }
    )
}

@Composable
private fun EditarPerfilDialog(
    nombreInicial: String,
    comensalesInicial: Int,
    ubicacionInicial: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, String) -> Unit
) {
    var nombre by remember { mutableStateOf(nombreInicial) }
    var comensales by remember { mutableStateOf(comensalesInicial.toString()) }
    var ubicacion by remember { mutableStateOf(ubicacionInicial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Editar hogar", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(
                    value = comensales,
                    onValueChange = { comensales = it.filter(Char::isDigit) },
                    label = { Text("Personas en casa") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(value = ubicacion, onValueChange = { ubicacion = it }, label = { Text("Ciudad") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(nombre, comensales.toIntOrNull() ?: 4, ubicacion) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBrand, contentColor = NavyPrimary)
            ) { Text("Guardar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) } }
    )
}

@Composable
private fun AgregarProductoManualDialog(
    onDismiss: () -> Unit,
    onAgregar: (String, Double, String, Int, Double) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var precio by remember { mutableStateOf("2.50") }
    var unidad by remember { mutableStateOf("unid") }
    var pasilloId by remember { mutableStateOf(5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Agregar artículo", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Producto (ej. Suavizante)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it.replace(",", ".") },
                        label = { Text("Cant.") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it.replace(",", ".") },
                        label = { Text("Est. $") },
                        prefix = { Text("$") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("unid", "kg", "L").forEach { u ->
                        FilterChip(selected = unidad == u, onClick = { unidad = u }, label = { Text(u) })
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PasilloSupermercado.ordenSupermercado.forEach { p ->
                        FilterChip(
                            selected = pasilloId == p.id,
                            onClick = { pasilloId = p.id },
                            label = { Text(p.nombreCompleto, maxLines = 1) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = cantidad.toDoubleOrNull() ?: 1.0
                    val pr = precio.toDoubleOrNull() ?: 1.0
                    if (nombre.isNotBlank()) onAgregar(nombre, c, unidad, pasilloId, pr)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBrand, contentColor = NavyPrimary)
            ) { Text("Agregar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) } }
    )
}

@Composable
private fun AgregarDespensaDialog(
    onDismiss: () -> Unit,
    onAgregar: (String, String, String, Int, Int?) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("Nevera") }
    var cantidadTexto by remember { mutableStateOf("500 g") }
    var diasVencer by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Agregar a Mi Despensa", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Producto") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Nevera", "Despensa").forEach { u ->
                        FilterChip(selected = ubicacion == u, onClick = { ubicacion = u }, label = { Text(u) })
                    }
                }
                OutlinedTextField(value = cantidadTexto, onValueChange = { cantidadTexto = it }, label = { Text("Cantidad restante") }, singleLine = true)
                OutlinedTextField(
                    value = diasVencer,
                    onValueChange = { diasVencer = it.filter(Char::isDigit) },
                    label = { Text("Días para vencer (opcional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank()) {
                        onAgregar(nombre, ubicacion, cantidadTexto, 100, diasVencer.toIntOrNull())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBrand, contentColor = NavyPrimary)
            ) { Text("Guardar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) } }
    )
}

@Composable
private fun AsignarRecetaDialog(
    dia: Int,
    recetas: List<RecetaEntity>,
    integrantes: List<IntegranteFamiliaEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, RecetaEntity, IntegranteFamiliaEntity?) -> Unit
) {
    var tipo by remember { mutableStateOf("Almuerzo") }
    var recetaSel by remember { mutableStateOf(recetas.firstOrNull()) }
    var miembroSel by remember { mutableStateOf<IntegranteFamiliaEntity?>(integrantes.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Asignar menú — Día $dia", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Desayuno", "Almuerzo", "Cena", "Postre").forEach { t ->
                        FilterChip(selected = tipo == t, onClick = { tipo = t }, label = { Text(t, maxLines = 1) })
                    }
                }
                if (integrantes.isNotEmpty()) {
                    Text("Perfil:", style = MaterialTheme.typography.labelMedium, color = NavyPrimary, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        integrantes.take(3).forEach { m ->
                            FilterChip(
                                selected = miembroSel?.id == m.id,
                                onClick = { miembroSel = m },
                                label = { Text(m.nombre, maxLines = 1) }
                            )
                        }
                    }
                }
                recetas.forEach { receta ->
                    FilterChip(
                        selected = recetaSel?.id == receta.id,
                        onClick = { recetaSel = receta },
                        label = { Text(receta.nombre, maxLines = 1) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { recetaSel?.let { onConfirm(tipo, it, miembroSel) } },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBrand, contentColor = NavyPrimary)
            ) { Text("Asignar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) } }
    )
}

@Composable
private fun AsignarIntegranteDialog(
    receta: RecetaEntity,
    porciones: Int,
    diaInicial: Int,
    diasCiclo: Int,
    integrantes: List<IntegranteFamiliaEntity>,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, IntegranteFamiliaEntity?) -> Unit
) {
    var dia by remember { mutableStateOf(diaInicial.coerceIn(1, diasCiclo)) }
    var tipo by remember { mutableStateOf(receta.categoria) }
    var miembroSel by remember { mutableStateOf<IntegranteFamiliaEntity?>(integrantes.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Agregar al Plan", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${receta.nombre} ($porciones raciones)", style = MaterialTheme.typography.titleSmall, color = FreshGreen, fontWeight = FontWeight.Bold)
                Text("Día (1–$diasCiclo):", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 2, 3, 4, 5).filter { it <= diasCiclo }.forEach { d ->
                        FilterChip(
                            selected = dia == d,
                            onClick = { dia = d },
                            label = { Text("$d") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberSoft,
                                selectedLabelColor = NavyPrimary,
                                containerColor = InputBg,
                                labelColor = TextMuted
                            )
                        )
                    }
                }
                Text("Momento:", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Desayuno", "Almuerzo", "Cena", "Postre").forEach { t ->
                        FilterChip(selected = tipo == t, onClick = { tipo = t }, label = { Text(t, maxLines = 1) })
                    }
                }
                if (integrantes.isNotEmpty()) {
                    Text("Asignar a:", style = MaterialTheme.typography.labelMedium, color = NavyPrimary, fontWeight = FontWeight.SemiBold)
                    integrantes.forEach { m ->
                        FilterChip(
                            selected = miembroSel?.id == m.id,
                            onClick = { miembroSel = m },
                            label = { Text("${m.nombre} · ${TipoDieta.fromCode(m.dieta).label}") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(dia, tipo, miembroSel) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBrand, contentColor = NavyPrimary)
            ) { Text("Asignar y consolidar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) } }
    )
}
