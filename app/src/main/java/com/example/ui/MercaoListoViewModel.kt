package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActividadFamiliarEntity
import com.example.data.local.CatalogIngredienteDto
import com.example.data.local.CatalogJsonLoader
import com.example.data.local.CicloCompra
import com.example.data.local.DespensaItemEntity
import com.example.data.local.HistorialCompraEntity
import com.example.data.local.IngredienteCatalogoEntity
import com.example.data.local.IntegranteFamiliaEntity
import com.example.data.local.ListaCompraItemEntity
import com.example.data.local.PlanMenuEntity
import com.example.data.local.PreferenciasUsuarioEntity
import com.example.data.local.PresupuestoEntity
import com.example.data.local.RecetaEntity
import com.example.data.local.SustitutoEntity
import com.example.data.local.TasaCambioEntity
import com.example.data.local.TipoDieta
import com.example.data.repository.MercaoListoRepository
import com.example.domain.PresupuestoMixtoCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogoFiltroState(
    val tipo: String? = null,        // null, "comida", "postre"
    val momento: String? = null,     // null, "desayuno", "almuerzo", "cena"
    val dieta: String? = null,       // null, "ESTANDAR", "SIN_GLUTEN", "VEGANO", "SIN_LACTOSA"
    val query: String = "",
    val ordenEconomico: Boolean = false,
    val limite: Int = 30
)

data class MercaoUiState(
    val cargando: Boolean = true,
    val prefs: PreferenciasUsuarioEntity = PreferenciasUsuarioEntity(),
    val integrantesFamilia: List<IntegranteFamiliaEntity> = emptyList(),
    val cicloActivo: CicloCompra = CicloCompra.QUINCENAL,
    val presupuestoLimiteUsd: Double = 95.0,
    val topeCajaUsd: Double = 40.0,
    val tasaBcv: Double = 64.50,
    val tasaFuente: String = "Caché BCV inicial (Offline)",
    val tasaFechaMillis: Long = System.currentTimeMillis(),
    val tasaEsManual: Boolean = false,
    val sincronizandoBcv: Boolean = false,
    val recetas: List<RecetaEntity> = emptyList(),
    val recetasEconomicas: List<RecetaEntity> = emptyList(),
    val recetasPlanMap: Map<Int, RecetaEntity> = emptyMap(),
    val catalogo: List<IngredienteCatalogoEntity> = emptyList(),
    val planMenu: List<PlanMenuEntity> = emptyList(),
    val listaCompras: List<ListaCompraItemEntity> = emptyList(),
    val despensaInventario: List<DespensaItemEntity> = emptyList(),
    val historialCompras: List<HistorialCompraEntity> = emptyList(),
    val sustitutos: List<SustitutoEntity> = emptyList(),
    val actividadFamiliar: List<ActividadFamiliarEntity> = emptyList(),
    val resumenModoCaja: PresupuestoMixtoCalculator.ResumenModoCaja = PresupuestoMixtoCalculator.calcularModoCaja(emptyList(), 40.0, 64.50),
    val resumenMixto: PresupuestoMixtoCalculator.ResumenMixtoReferencial = PresupuestoMixtoCalculator.calcular(emptyList(), 64.50, 0.0),
    val efectivoUsdIngresado: Double = 20.0,
    val diaSeleccionadoPlan: Int = 1,
    val filtroPasilloId: Int? = null,
    val busquedaLista: String = "",
    val recetaCocinaId: Int = 1,
    val porcionesCocina: Int = 4,
    val ingredientesCocinaCheck: Set<Int> = emptySet(),
    val pasoActivoOrden: Int = 0,
    val itemSustituir: ListaCompraItemEntity? = null
)

data class TimerCocinaState(
    val pasoIndex: Int = -1,
    val tituloPaso: String = "",
    val duracionInicialSegundos: Int = 300,
    val segundosRestantes: Int = 300,
    val corriendo: Boolean = false,
    val finalizado: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MercaoListoViewModel(
    private val repository: MercaoListoRepository
) : ViewModel() {

    private val _efectivoUsd = MutableStateFlow(20.0)
    private val _diaSeleccionado = MutableStateFlow(1)
    private val _filtroPasilloId = MutableStateFlow<Int?>(null)
    private val _busquedaLista = MutableStateFlow("")
    private val _sincronizandoBcv = MutableStateFlow(false)
    private val _recetaCocinaId = MutableStateFlow(1)
    private val _porcionesCocina = MutableStateFlow(4)
    private val _ingredientesCheck = MutableStateFlow<Set<Int>>(emptySet())
    private val _pasoActivoOrden = MutableStateFlow(0)
    private val _cargando = MutableStateFlow(true)
    private val _itemSustituir = MutableStateFlow<ListaCompraItemEntity?>(null)
    private val _recetasPlanMap = MutableStateFlow<Map<Int, RecetaEntity>>(emptyMap())

    private val _catalogoFiltro = MutableStateFlow(CatalogoFiltroState())
    val catalogoFiltro: StateFlow<CatalogoFiltroState> = _catalogoFiltro.asStateFlow()

    val catalogoFiltrado: StateFlow<List<RecetaEntity>> = _catalogoFiltro
        .flatMapLatest { f ->
            repository.observeCatalogoFiltrado(
                tipo = f.tipo,
                momento = f.momento,
                dieta = f.dieta,
                query = f.query.trim(),
                ordenEconomico = f.ordenEconomico,
                limit = f.limite
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val catalogoTotalConteo: StateFlow<Int> = _catalogoFiltro
        .flatMapLatest { f ->
            repository.observeConteoFiltrado(
                tipo = f.tipo,
                momento = f.momento,
                dieta = f.dieta,
                query = f.query.trim()
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recetaActivaCocina: StateFlow<RecetaEntity?> = _recetaCocinaId
        .flatMapLatest { id -> repository.observeRecetaPorId(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val pasosRecetaActiva: StateFlow<List<String>> = recetaActivaCocina
        .map { r -> if (r != null) CatalogJsonLoader.parsePasos(r) else emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ingredientesRecetaActiva: StateFlow<List<CatalogIngredienteDto>> = recetaActivaCocina
        .map { r -> if (r != null) CatalogJsonLoader.parseIngredientes(r) else emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _timerState = MutableStateFlow(TimerCocinaState())
    val timerState: StateFlow<TimerCocinaState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    private val _mensajes = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val mensajes: SharedFlow<String> = _mensajes.asSharedFlow()

    private data class CoreDbBundle(
        val prefs: PreferenciasUsuarioEntity = PreferenciasUsuarioEntity(),
        val integrantes: List<IntegranteFamiliaEntity> = emptyList(),
        val recetas: List<RecetaEntity> = emptyList(),
        val recetasEconomicas: List<RecetaEntity> = emptyList(),
        val catalogo: List<IngredienteCatalogoEntity> = emptyList(),
        val planMenu: List<PlanMenuEntity> = emptyList(),
        val lista: List<ListaCompraItemEntity> = emptyList(),
        val despensa: List<DespensaItemEntity> = emptyList(),
        val historial: List<HistorialCompraEntity> = emptyList(),
        val sustitutos: List<SustitutoEntity> = emptyList(),
        val actividad: List<ActividadFamiliarEntity> = emptyList(),
        val presupuesto: PresupuestoEntity? = null,
        val tasa: TasaCambioEntity? = null
    )

    private data class LocalControlsBundle(
        val efectivoUsd: Double = 20.0,
        val diaSeleccionado: Int = 1,
        val filtroPasilloId: Int? = null,
        val busquedaLista: String = "",
        val sincronizandoBcv: Boolean = false,
        val recetaCocinaId: Int = 1,
        val porcionesCocina: Int = 4,
        val ingredientesCheck: Set<Int> = emptySet(),
        val pasoActivoOrden: Int = 0,
        val cargando: Boolean = true,
        val itemSustituir: ListaCompraItemEntity? = null,
        val recetasPlanMap: Map<Int, RecetaEntity> = emptyMap()
    )

    private val dbPart1 = combine(
        repository.recetasDestacadasFlow,
        repository.recetasEconomicasFlow,
        repository.catalogoFlow,
        repository.planMenuFlow,
        repository.listaCompraFlow
    ) { recetas, economicas, catalogo, plan, lista ->
        CoreDbBundle(
            recetas = recetas,
            recetasEconomicas = economicas,
            catalogo = catalogo,
            planMenu = plan,
            lista = lista
        )
    }

    private val dbPart2 = combine(
        repository.despensaFlow,
        repository.historialFlow,
        repository.sustitutosFlow,
        repository.actividadFamiliarFlow,
        repository.integrantesFlow
    ) { despensa, historial, sustitutos, actividad, integrantes ->
        CoreDbBundle(
            despensa = despensa,
            historial = historial,
            sustitutos = sustitutos,
            actividad = actividad,
            integrantes = integrantes
        )
    }

    private val dbPart3 = combine(
        repository.preferenciasFlow,
        repository.presupuestoFlow,
        repository.tasaBcvFlow
    ) { prefs, presupuesto, tasa ->
        Triple(prefs ?: PreferenciasUsuarioEntity(), presupuesto, tasa)
    }

    private val dbFlow = combine(dbPart1, dbPart2, dbPart3) { p1, p2, (prefs, presupuesto, tasa) ->
        p1.copy(
            prefs = prefs,
            integrantes = p2.integrantes,
            despensa = p2.despensa,
            historial = p2.historial,
            sustitutos = p2.sustitutos,
            actividad = p2.actividad,
            presupuesto = presupuesto,
            tasa = tasa
        )
    }

    private val ctrlPart1 = combine(
        _efectivoUsd,
        _diaSeleccionado,
        _filtroPasilloId,
        _busquedaLista,
        _sincronizandoBcv
    ) { e, d, f, b, s ->
        LocalControlsBundle(e, d, f, b, s)
    }

    private val ctrlPart2 = combine(
        _recetaCocinaId,
        _porcionesCocina,
        _ingredientesCheck,
        _pasoActivoOrden,
        _cargando
    ) { r, p, ch, pa, ca ->
        LocalControlsBundle(
            recetaCocinaId = r,
            porcionesCocina = p,
            ingredientesCheck = ch,
            pasoActivoOrden = pa,
            cargando = ca
        )
    }

    private val controlsFlow = combine(ctrlPart1, ctrlPart2, _itemSustituir, _recetasPlanMap) { a, b, sus, pMap ->
        a.copy(
            recetaCocinaId = b.recetaCocinaId,
            porcionesCocina = b.porcionesCocina,
            ingredientesCheck = b.ingredientesCheck,
            pasoActivoOrden = b.pasoActivoOrden,
            cargando = b.cargando,
            itemSustituir = sus,
            recetasPlanMap = pMap
        )
    }

    val uiState: StateFlow<MercaoUiState> = combine(dbFlow, controlsFlow) { db, ctrl ->
        val ciclo = CicloCompra.entries.firstOrNull { it.name == db.presupuesto?.ciclo } ?: CicloCompra.QUINCENAL
        val tasaValor = db.tasa?.valorVesPorUsd ?: 64.50
        val topeCaja = db.presupuesto?.topeCajaUsd ?: 40.0
        val resumenCaja = PresupuestoMixtoCalculator.calcularModoCaja(
            items = db.lista,
            topeUsd = topeCaja,
            tasaBcv = tasaValor
        )
        val resumenMixto = PresupuestoMixtoCalculator.calcular(
            items = db.lista,
            tasaBcv = tasaValor,
            efectivoUsdIngresado = ctrl.efectivoUsd
        )

        MercaoUiState(
            cargando = ctrl.cargando && db.recetas.isEmpty(),
            prefs = db.prefs,
            integrantesFamilia = db.integrantes,
            cicloActivo = ciclo,
            presupuestoLimiteUsd = db.presupuesto?.montoLimiteUsd ?: 95.0,
            topeCajaUsd = topeCaja,
            tasaBcv = tasaValor,
            tasaFuente = db.tasa?.fuente ?: "Caché BCV inicial (Offline)",
            tasaFechaMillis = db.tasa?.fechaActualizacion ?: System.currentTimeMillis(),
            tasaEsManual = db.tasa?.esManual ?: false,
            sincronizandoBcv = ctrl.sincronizandoBcv,
            recetas = db.recetas,
            recetasEconomicas = db.recetasEconomicas,
            recetasPlanMap = ctrl.recetasPlanMap,
            catalogo = db.catalogo,
            planMenu = db.planMenu,
            listaCompras = db.lista,
            despensaInventario = db.despensa,
            historialCompras = db.historial,
            sustitutos = db.sustitutos,
            actividadFamiliar = db.actividad,
            resumenModoCaja = resumenCaja,
            resumenMixto = resumenMixto,
            efectivoUsdIngresado = ctrl.efectivoUsd,
            diaSeleccionadoPlan = ctrl.diaSeleccionado.coerceIn(1, ciclo.dias),
            filtroPasilloId = ctrl.filtroPasilloId,
            busquedaLista = ctrl.busquedaLista,
            recetaCocinaId = ctrl.recetaCocinaId,
            porcionesCocina = ctrl.porcionesCocina,
            ingredientesCocinaCheck = ctrl.ingredientesCheck,
            pasoActivoOrden = ctrl.pasoActivoOrden,
            itemSustituir = ctrl.itemSustituir
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MercaoUiState())

    init {
        viewModelScope.launch {
            repository.inicializarYConsolidar()
            _cargando.value = false
        }
        viewModelScope.launch {
            repository.planMenuFlow.collect { plan ->
                val ids = plan.map { it.recetaId }.distinct()
                if (ids.isNotEmpty()) {
                    val fetched = repository.obtenerRecetasPorIds(ids)
                    _recetasPlanMap.value = fetched.associateBy { it.id }
                } else {
                    _recetasPlanMap.value = emptyMap()
                }
            }
        }
    }

    // --- Catálogo Masivo de 700 Recetas (filtros + paginación rápida) ---

    fun setCatalogoTipo(tipo: String?) {
        _catalogoFiltro.update { it.copy(tipo = tipo, momento = if (tipo == "postre") null else it.momento, limite = 30) }
    }

    fun setCatalogoMomento(momento: String?) {
        _catalogoFiltro.update { it.copy(momento = momento, limite = 30) }
    }

    fun setCatalogoDieta(dieta: String?) {
        _catalogoFiltro.update { it.copy(dieta = dieta, limite = 30) }
    }

    fun setCatalogoQuery(query: String) {
        _catalogoFiltro.update { it.copy(query = query, limite = 30) }
    }

    fun toggleCatalogoOrdenEconomico() {
        _catalogoFiltro.update { it.copy(ordenEconomico = !it.ordenEconomico, limite = 30) }
    }

    fun cargarMasRecetas() {
        _catalogoFiltro.update { it.copy(limite = (it.limite + 30).coerceAtMost(700)) }
    }

    // --- Perfiles Familiares ---

    fun agregarIntegrante(nombre: String, dieta: TipoDieta) {
        viewModelScope.launch {
            repository.agregarIntegrante(nombre, dieta)
            _mensajes.tryEmit("Perfil \"$nombre\" (${dieta.label}) creado")
        }
    }

    fun actualizarIntegrante(id: Int, nombre: String, dieta: TipoDieta, activo: Boolean) {
        viewModelScope.launch {
            repository.actualizarIntegrante(id, nombre, dieta, activo)
            _mensajes.tryEmit("Perfil actualizado")
        }
    }

    fun eliminarIntegrante(id: Int) {
        viewModelScope.launch {
            repository.eliminarIntegrante(id)
            _mensajes.tryEmit("Perfil eliminado")
        }
    }

    // --- Onboarding y Preferencias ---

    fun completarOnboarding(
        nombreHogar: String,
        comensales: Int,
        ciclo: CicloCompra,
        presupuestoOpcionalUsd: Double?
    ) {
        viewModelScope.launch {
            repository.completarOnboarding(nombreHogar, comensales, ciclo, presupuestoOpcionalUsd)
            _mensajes.tryEmit("¡Tu plan ${ciclo.label} está listo!")
        }
    }

    fun reabrirOnboarding() {
        viewModelScope.launch { repository.reabrirOnboarding() }
    }

    fun actualizarPreferenciasHogar(nombre: String, comensales: Int, ubicacion: String) {
        viewModelScope.launch {
            repository.actualizarPreferenciasHogar(nombre, comensales, ubicacion)
            _mensajes.tryEmit("Perfil del hogar guardado")
        }
    }

    fun cambiarMiembroActivo(miembro: String) {
        viewModelScope.launch {
            repository.cambiarMiembroActivo(miembro)
            _mensajes.tryEmit("Editando ahora como $miembro")
        }
    }

    // --- Presupuesto, Ciclos, Tope Caja y Tasa ---

    fun seleccionarCiclo(ciclo: CicloCompra) {
        viewModelScope.launch {
            repository.actualizarCiclo(ciclo)
            _diaSeleccionado.value = _diaSeleccionado.value.coerceIn(1, ciclo.dias)
            _mensajes.tryEmit("Ciclo ${ciclo.label} activo · lista consolidada")
        }
    }

    fun guardarPresupuestoUsd(monto: Double) {
        viewModelScope.launch {
            repository.actualizarPresupuestoUsd(monto)
            _mensajes.tryEmit("Presupuesto actualizado")
        }
    }

    fun guardarTopeCajaUsd(topeUsd: Double) {
        viewModelScope.launch {
            repository.actualizarTopeCajaUsd(topeUsd)
            _mensajes.tryEmit("Tope en Mano actualizado: $${"%.2f".format(topeUsd)}")
        }
    }

    fun sincronizarTasaBcv() {
        if (_sincronizandoBcv.value) return
        viewModelScope.launch {
            _sincronizandoBcv.value = true
            val result = repository.sincronizarTasaBcv()
            _sincronizandoBcv.value = false
            result.fold(
                onSuccess = { nueva ->
                    _mensajes.tryEmit("Tasa actualizada: Bs. ${"%.2f".format(nueva)}")
                },
                onFailure = {
                    _mensajes.tryEmit("Modo Offline · usando tasa en caché")
                }
            )
        }
    }

    fun guardarTasaManual(valorVes: Double) {
        viewModelScope.launch {
            repository.guardarTasaManual(valorVes)
            _mensajes.tryEmit("Tasa referencial guardada offline")
        }
    }

    // --- Lista de Compras ---

    fun toggleItemComprado(item: ListaCompraItemEntity) {
        viewModelScope.launch { repository.toggleItemComprado(item) }
    }

    fun cambiarCantidadItem(item: ListaCompraItemEntity, delta: Double) {
        viewModelScope.launch { repository.actualizarCantidadLista(item, delta) }
    }

    fun setFiltroPasillo(pasilloId: Int?) {
        _filtroPasilloId.value = pasilloId
    }

    fun setBusquedaLista(query: String) {
        _busquedaLista.value = query
    }

    fun agregarProductoManual(nombre: String, cantidad: Double, unidad: String, pasilloId: Int, precioUsd: Double) {
        if (nombre.isBlank()) return
        viewModelScope.launch {
            repository.agregarProductoManual(nombre, cantidad, unidad, pasilloId, precioUsd)
            _mensajes.tryEmit("Agregado \"$nombre\" a tu lista")
        }
    }

    fun eliminarItemLista(item: ListaCompraItemEntity) {
        viewModelScope.launch {
            repository.eliminarItemLista(item.ingredienteId)
            _mensajes.tryEmit("Eliminado de la lista")
        }
    }

    // --- Planificador ---

    fun seleccionarDiaPlan(dia: Int) {
        _diaSeleccionado.value = dia
    }

    fun toggleEnDespensa(ingredienteId: Int, enDespensa: Boolean) {
        viewModelScope.launch { repository.toggleEnDespensa(ingredienteId, enDespensa) }
    }

    fun agregarRecetaAlPlan(
        dia: Int,
        comidaTipo: String,
        recetaId: Int,
        porciones: Int,
        integranteId: Int? = null,
        integranteNombre: String = "Hogar",
        dieta: String = TipoDieta.ESTANDAR.code
    ) {
        viewModelScope.launch {
            repository.agregarRecetaAlPlan(dia, comidaTipo, recetaId, porciones, integranteId, integranteNombre, dieta)
            _mensajes.tryEmit("Asignado al Día $dia ($integranteNombre) · lista unificada")
        }
    }

    fun eliminarDelPlan(planId: Int) {
        viewModelScope.launch {
            repository.eliminarDelPlan(planId)
            _mensajes.tryEmit("Comida quitada del plan")
        }
    }

    fun actualizarPorcionesPlan(planId: Int, porciones: Int) {
        viewModelScope.launch { repository.actualizarPorcionesPlan(planId, porciones) }
    }

    // --- Modo Cocina ---

    fun abrirRecetaEnCocina(receta: RecetaEntity, porcionesIniciales: Int = receta.porcionesBase) {
        _recetaCocinaId.value = receta.id
        _porcionesCocina.value = porcionesIniciales.coerceIn(1, 20)
        _ingredientesCheck.value = emptySet()
        _pasoActivoOrden.value = 0
        detenerTimer()
    }

    fun cambiarPorcionesCocina(delta: Int) {
        _porcionesCocina.update { (it + delta).coerceIn(1, 24) }
    }

    fun toggleIngredienteCocina(index: Int) {
        _ingredientesCheck.update { set -> if (index in set) set - index else set + index }
    }

    fun seleccionarPasoCocina(index: Int, titulo: String, duracionSeg: Int = 300) {
        _pasoActivoOrden.value = index
        if (_timerState.value.pasoIndex != index) {
            detenerTimer()
            _timerState.value = TimerCocinaState(
                pasoIndex = index,
                tituloPaso = titulo,
                duracionInicialSegundos = duracionSeg,
                segundosRestantes = duracionSeg
            )
        }
    }

    fun toggleTimerPaso(index: Int, titulo: String, duracionSeg: Int = 300) {
        if (_timerState.value.pasoIndex != index) {
            seleccionarPasoCocina(index, titulo, duracionSeg)
        }
        if (_timerState.value.corriendo) pausarTimer() else iniciarTimer()
    }

    private fun iniciarTimer() {
        timerJob?.cancel()
        if (_timerState.value.segundosRestantes <= 0) {
            _timerState.update { it.copy(segundosRestantes = it.duracionInicialSegundos, finalizado = false) }
        }
        _timerState.update { it.copy(corriendo = true, finalizado = false) }
        timerJob = viewModelScope.launch {
            while (_timerState.value.corriendo && _timerState.value.segundosRestantes > 0) {
                delay(1000L)
                _timerState.update { state ->
                    val next = (state.segundosRestantes - 1).coerceAtLeast(0)
                    state.copy(segundosRestantes = next, corriendo = next > 0, finalizado = next == 0)
                }
            }
            if (_timerState.value.finalizado) {
                _mensajes.tryEmit("¡Tiempo listo en \"${_timerState.value.tituloPaso}\"!")
            }
        }
    }

    private fun pausarTimer() {
        timerJob?.cancel()
        _timerState.update { it.copy(corriendo = false) }
    }

    fun resetTimerPaso(index: Int, titulo: String, duracionSeg: Int = 300) {
        timerJob?.cancel()
        _timerState.value = TimerCocinaState(
            pasoIndex = index,
            tituloPaso = titulo,
            duracionInicialSegundos = duracionSeg,
            segundosRestantes = duracionSeg
        )
    }

    private fun detenerTimer() {
        timerJob?.cancel()
        _timerState.value = TimerCocinaState()
    }

    // --- Presupuesto Mixto ---

    fun actualizarEfectivoUsd(monto: Double) {
        _efectivoUsd.value = monto.coerceAtLeast(0.0)
    }

    fun notificarCopiaMontoBs() {
        _mensajes.tryEmit("Monto estimado en Bs. copiado")
    }

    // --- Despensa ---

    fun agregarItemDespensa(nombre: String, ubicacion: String, cantidadTexto: String, porcentaje: Int, diasVencer: Int?) {
        if (nombre.isBlank()) return
        viewModelScope.launch {
            repository.agregarItemDespensa(nombre, ubicacion, cantidadTexto, porcentaje, diasVencer)
            _mensajes.tryEmit("\"$nombre\" guardado en tu $ubicacion · descontado de la lista")
        }
    }

    fun actualizarPorcentajeDespensa(id: Int, porcentaje: Int) {
        viewModelScope.launch { repository.actualizarPorcentajeDespensa(id, porcentaje) }
    }

    fun eliminarItemDespensa(id: Int) {
        viewModelScope.launch { repository.eliminarItemDespensa(id) }
    }

    // --- Escáner ---

    fun guardarPrecioEscaneado(ingredienteId: Int?, nombre: String, precioUsd: Double, cantidad: Double, sumarALista: Boolean) {
        viewModelScope.launch {
            repository.actualizarPrecioDesdeEscaner(ingredienteId, nombre, precioUsd, cantidad, sumarALista)
            _mensajes.tryEmit(
                if (sumarALista) "Sumado \"$nombre\" con precio de anaquel"
                else "Precio referencial actualizado"
            )
        }
    }

    // --- Historial ---

    fun registrarCompraEnHistorial() {
        viewModelScope.launch {
            repository.registrarCompraEnHistorial()
            _mensajes.tryEmit("Compra guardada en tu historial local")
        }
    }

    // --- Sustitutos ---

    fun abrirSustitutosPara(item: ListaCompraItemEntity) {
        _itemSustituir.value = item
    }

    fun aplicarSustituto(itemOriginal: ListaCompraItemEntity, sustituto: SustitutoEntity) {
        viewModelScope.launch {
            repository.aplicarSustituto(itemOriginal, sustituto)
            _itemSustituir.value = null
            _mensajes.tryEmit("Reemplazado por ${sustituto.nombreSustituto}")
        }
    }

    // --- Respaldo y Restauración Local JSON ---

    suspend fun exportarBackupJson(): String = repository.exportarBackupJson()

    fun importarBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.importarBackupJson(rawJson)
            result.fold(
                onSuccess = { count ->
                    _mensajes.tryEmit("Respaldo restaurado ($count registros)")
                },
                onFailure = {
                    _mensajes.tryEmit("Archivo JSON inválido o dañado")
                }
            )
        }
    }

    fun notificarMensaje(texto: String) {
        _mensajes.tryEmit(texto)
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    class Factory(private val repository: MercaoListoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MercaoListoViewModel(repository) as T
        }
    }
}
