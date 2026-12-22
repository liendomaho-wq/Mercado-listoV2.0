package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PreferenciasDao {
    @Query("SELECT * FROM preferencias_usuario WHERE id = 1")
    fun observePreferencias(): Flow<PreferenciasUsuarioEntity?>

    @Query("SELECT * FROM preferencias_usuario WHERE id = 1")
    suspend fun getPreferencias(): PreferenciasUsuarioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferencias(prefs: PreferenciasUsuarioEntity)
}

@Dao
interface IntegranteDao {
    @Query("SELECT * FROM integrantes_familia ORDER BY id ASC")
    fun observeIntegrantes(): Flow<List<IntegranteFamiliaEntity>>

    @Query("SELECT * FROM integrantes_familia ORDER BY id ASC")
    suspend fun getIntegrantesList(): List<IntegranteFamiliaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: IntegranteFamiliaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<IntegranteFamiliaEntity>)

    @Query("UPDATE integrantes_familia SET nombre = :nombre, dieta = :dieta, activo = :activo WHERE id = :id")
    suspend fun update(id: Int, nombre: String, dieta: String, activo: Boolean)

    @Query("DELETE FROM integrantes_familia WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM integrantes_familia")
    suspend fun clearAll()
}

@Dao
interface RecetaDao {
    @Query("SELECT COUNT(*) FROM recetas")
    suspend fun count(): Int

    @Query("SELECT id FROM recetas")
    suspend fun getAllIds(): List<Int>

    @Query("SELECT * FROM recetas WHERE id = :id")
    suspend fun getById(id: Int): RecetaEntity?

    @Query("SELECT * FROM recetas WHERE id = :id")
    fun observeById(id: Int): Flow<RecetaEntity?>

    @Query("SELECT * FROM recetas WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Int>): List<RecetaEntity>

    @Query("SELECT * FROM recetas WHERE tipo = 'comida' ORDER BY costoPorPorcionUsd ASC LIMIT :limit")
    fun observeEconomicas(limit: Int = 20): Flow<List<RecetaEntity>>

    @Query("SELECT * FROM recetas WHERE tipo = 'comida' ORDER BY id ASC LIMIT :limit")
    fun observeRecetasDestacadas(limit: Int = 40): Flow<List<RecetaEntity>>

    @Query(
        """
        SELECT * FROM recetas
        WHERE (:tipo IS NULL OR tipo = :tipo)
          AND (:momento IS NULL OR momento = :momento)
          AND (:dieta IS NULL OR dietasCsv LIKE '%' || :dieta || '%')
          AND (:query = '' OR nombre LIKE '%' || :query || '%' OR descripcion LIKE '%' || :query || '%')
        ORDER BY 
          CASE WHEN :ordenEconomico = 1 THEN costoPorPorcionUsd ELSE 9999 END ASC,
          id ASC
        LIMIT :limit
        """
    )
    fun observeCatalogoFiltrado(
        tipo: String?,
        momento: String?,
        dieta: String?,
        query: String,
        ordenEconomico: Boolean,
        limit: Int
    ): Flow<List<RecetaEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM recetas
        WHERE (:tipo IS NULL OR tipo = :tipo)
          AND (:momento IS NULL OR momento = :momento)
          AND (:dieta IS NULL OR dietasCsv LIKE '%' || :dieta || '%')
          AND (:query = '' OR nombre LIKE '%' || :query || '%' OR descripcion LIKE '%' || :query || '%')
        """
    )
    fun observeConteoFiltrado(
        tipo: String?,
        momento: String?,
        dieta: String?,
        query: String
    ): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecetas(recetas: List<RecetaEntity>)
}

@Dao
interface IngredienteDao {
    @Query("SELECT * FROM ingredientes_catalogo ORDER BY pasilloId ASC, nombre ASC")
    fun observeCatalogo(): Flow<List<IngredienteCatalogoEntity>>

    @Query("SELECT * FROM ingredientes_catalogo")
    suspend fun getCatalogoList(): List<IngredienteCatalogoEntity>

    @Query("UPDATE ingredientes_catalogo SET enDespensa = :enDespensa WHERE id = :id")
    suspend fun updateEnDespensa(id: Int, enDespensa: Boolean)

    @Query("UPDATE ingredientes_catalogo SET precioAnteriorUsd = precioUnitarioUsd, precioUnitarioUsd = :nuevoPrecio WHERE id = :id")
    suspend fun updatePrecioReferencial(id: Int, nuevoPrecio: Double)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatalogo(items: List<IngredienteCatalogoEntity>)
}

@Dao
interface PlanMenuDao {
    @Query("SELECT * FROM plan_menu ORDER BY diaCiclo ASC, id ASC")
    fun observePlanMenu(): Flow<List<PlanMenuEntity>>

    @Query("SELECT * FROM plan_menu")
    suspend fun getPlanMenuList(): List<PlanMenuEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanItem(item: PlanMenuEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPlan(items: List<PlanMenuEntity>)

    @Query("DELETE FROM plan_menu WHERE id = :id")
    suspend fun deletePlanItem(id: Int)

    @Query("UPDATE plan_menu SET porciones = :porciones WHERE id = :id")
    suspend fun updatePorciones(id: Int, porciones: Int)

    @Query("DELETE FROM plan_menu")
    suspend fun clearAll()
}

@Dao
interface ListaCompraDao {
    @Query("SELECT * FROM lista_compras ORDER BY pasilloId ASC, excluidoPorDespensa ASC, comprado ASC, nombre ASC")
    fun observeLista(): Flow<List<ListaCompraItemEntity>>

    @Query("SELECT * FROM lista_compras")
    suspend fun getListaSnapshot(): List<ListaCompraItemEntity>

    @Query("UPDATE lista_compras SET comprado = :comprado, actualizadoPor = :miembro WHERE ingredienteId = :ingredienteId")
    suspend fun updateComprado(ingredienteId: Int, comprado: Boolean, miembro: String)

    @Query("UPDATE lista_compras SET cantidadTotal = :cantidad, subtotalUsd = :subtotal, actualizadoPor = :miembro WHERE ingredienteId = :ingredienteId")
    suspend fun updateCantidad(ingredienteId: Int, cantidad: Double, subtotal: Double, miembro: String)

    @Query("DELETE FROM lista_compras WHERE ingredienteId = :ingredienteId")
    suspend fun deleteItem(ingredienteId: Int)

    @Query("DELETE FROM lista_compras WHERE esExtraManual = 0")
    suspend fun clearGeneratedItems()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ListaCompraItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ListaCompraItemEntity)

    @Transaction
    suspend fun replaceGeneratedItems(items: List<ListaCompraItemEntity>) {
        clearGeneratedItems()
        insertItems(items)
    }
}

@Dao
interface DespensaDao {
    @Query("SELECT * FROM despensa_inventario ORDER BY CASE WHEN diasParaVencer IS NULL THEN 999 ELSE diasParaVencer END ASC, nombre ASC")
    fun observeDespensa(): Flow<List<DespensaItemEntity>>

    @Query("SELECT * FROM despensa_inventario")
    suspend fun getDespensaList(): List<DespensaItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DespensaItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: DespensaItemEntity)

    @Query("UPDATE despensa_inventario SET porcentajeRestante = :porcentaje WHERE id = :id")
    suspend fun updatePorcentaje(id: Int, porcentaje: Int)

    @Query("DELETE FROM despensa_inventario WHERE id = :id")
    suspend fun deleteItem(id: Int)

    @Query("DELETE FROM despensa_inventario")
    suspend fun clearAll()
}

@Dao
interface HistorialDao {
    @Query("SELECT * FROM historial_compras ORDER BY fechaMillis ASC")
    fun observeHistorial(): Flow<List<HistorialCompraEntity>>

    @Query("SELECT * FROM historial_compras ORDER BY fechaMillis ASC")
    suspend fun getHistorialList(): List<HistorialCompraEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HistorialCompraEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompra(item: HistorialCompraEntity)

    @Query("DELETE FROM historial_compras")
    suspend fun clearAll()
}

@Dao
interface SustitutosDao {
    @Query("SELECT * FROM sustitutos_emergencia ORDER BY precioUnitarioUsd ASC")
    fun observeTodosSustitutos(): Flow<List<SustitutoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SustitutoEntity>)
}

@Dao
interface ActividadFamiliarDao {
    @Query("SELECT * FROM actividad_familiar ORDER BY timestampMillis DESC LIMIT 15")
    fun observeActividad(): Flow<List<ActividadFamiliarEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ActividadFamiliarEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ActividadFamiliarEntity>)
}

@Dao
interface PresupuestoDao {
    @Query("SELECT * FROM presupuesto WHERE id = 1")
    fun observePresupuesto(): Flow<PresupuestoEntity?>

    @Query("SELECT * FROM presupuesto WHERE id = 1")
    suspend fun getPresupuesto(): PresupuestoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPresupuesto(presupuesto: PresupuestoEntity)
}

@Dao
interface TasaCambioDao {
    @Query("SELECT * FROM tasas_cambio WHERE codigo = 'BCV_USD'")
    fun observeTasaBcv(): Flow<TasaCambioEntity?>

    @Query("SELECT * FROM tasas_cambio WHERE codigo = 'BCV_USD'")
    suspend fun getTasaBcv(): TasaCambioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasa(tasa: TasaCambioEntity)
}
