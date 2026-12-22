package com.example

import com.example.data.local.IngredienteCatalogoEntity
import com.example.data.local.ListaCompraItemEntity
import com.example.data.local.PlanMenuEntity
import com.example.data.local.RecetaEntity
import com.example.data.local.TipoDieta
import com.example.domain.ConsolidacionEngine
import com.example.domain.PresupuestoMixtoCalculator
import com.example.domain.RindeMasComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MercaoListoAlgorithmsTest {

    @Test
    fun consolidacion_multiDieta_fusionaCebollaYDescuentaDespensa() {
        val recetaEstandar = RecetaEntity(
            id = 1,
            nombre = "Pabellón Criollo",
            descripcion = "Test",
            dietasCsv = TipoDieta.ESTANDAR.code,
            porcionesBase = 4,
            ingredientesJson = """
                [
                  {"nombre":"Cebolla","cantidad":0.5,"unidad":"kg","pasillo":"Verduras/Hortalizas","precioRefUsd":1.8},
                  {"nombre":"Aceite vegetal","cantidad":0.1,"unidad":"L","pasillo":"Víveres","precioRefUsd":2.9}
                ]
            """.trimIndent()
        )
        val recetaVegana = RecetaEntity(
            id = 2,
            nombre = "Guiso Vegano",
            descripcion = "Test",
            dietasCsv = TipoDieta.VEGANO.code,
            porcionesBase = 2,
            ingredientesJson = """
                [
                  {"nombre":"cebolla","cantidad":0.25,"unidad":"kg","pasillo":"Verduras/Hortalizas","precioRefUsd":1.8},
                  {"nombre":"Caraotas negras","cantidad":0.5,"unidad":"kg","pasillo":"Víveres","precioRefUsd":2.6}
                ]
            """.trimIndent()
        )
        val catalogo = listOf(
            IngredienteCatalogoEntity(1, "Cebolla", "kg", 1, 1.80, enDespensa = false),
            IngredienteCatalogoEntity(14, "Aceite vegetal", "L", 2, 2.90, enDespensa = true),
            IngredienteCatalogoEntity(13, "Caraotas negras", "kg", 2, 2.60, enDespensa = false)
        )
        val plan = listOf(
            PlanMenuEntity(id = 1, diaCiclo = 1, comidaTipo = "Almuerzo", recetaId = 1, porciones = 4),
            PlanMenuEntity(id = 2, diaCiclo = 1, comidaTipo = "Almuerzo", recetaId = 2, porciones = 4) // factor 2.0
        )

        val res = ConsolidacionEngine.consolidarDesdeCatalogoJson(
            planMenu = plan,
            diasCiclo = 15,
            recetas = listOf(recetaEstandar, recetaVegana),
            catalogo = catalogo
        )

        // Debe haber solo 3 líneas únicas: Cebolla (0.5 + 0.5 = 1.0 kg), Caraotas (1.0 kg), Aceite (en despensa)
        assertEquals(3, res.itemsGenerados.size)
        val cebolla = res.itemsGenerados.first { it.nombre == "Cebolla" }
        assertEquals(1.0, cebolla.cantidadTotal, 0.001)
        assertFalse(cebolla.excluidoPorDespensa)

        val aceite = res.itemsGenerados.first { it.nombre == "Aceite vegetal" }
        assertTrue(aceite.excluidoPorDespensa)
        assertEquals(0.29, res.ahorroDespensaUsd, 0.001)
    }

    @Test
    fun rindeMas_identificaPresentacionMasEconomicaPorUnidad() {
        val opciones = listOf(
            RindeMasComparator.OpcionProducto("Pequeña", 1.20, 0.5, "kg"),   // $2.40/kg
            RindeMasComparator.OpcionProducto("Mediana", 2.10, 1.0, "kg"),   // $2.10/kg
            RindeMasComparator.OpcionProducto("Familiar", 5.40, 3.0, "kg")   // $1.80/kg
        )
        val res = RindeMasComparator.compararOpcionesProducto(opciones)
        assertEquals("Familiar", res.first().opcion.etiqueta)
        assertTrue(res.first().esMasEconomica)
        assertEquals(1.80, res.first().precioPorUnidadBaseUsd, 0.001)
        assertEquals(25, res.first().ahorroPorcentualVsPeor)
    }

    @Test
    fun modoCaja_calculaTopeEnManoYAlertaExceso() {
        val items = listOf(
            ListaCompraItemEntity(1, "Pollo", "kg", 2.0, 3, 6.0, 12.0, comprado = true),
            ListaCompraItemEntity(2, "Harina", "kg", 2.0, 2, 1.2, 2.4, comprado = true),
            ListaCompraItemEntity(3, "Cebolla", "kg", 1.0, 1, 1.8, 1.8, comprado = false)
        )
        val dentro = PresupuestoMixtoCalculator.calcularModoCaja(items, topeUsd = 40.0, tasaBcv = 60.0)
        assertEquals(14.4, dentro.enCarritoUsd, 0.001)
        assertEquals(25.6, dentro.disponibleUsd, 0.001)
        assertFalse(dentro.excedeTope)

        val excede = PresupuestoMixtoCalculator.calcularModoCaja(items, topeUsd = 10.0, tasaBcv = 60.0)
        assertTrue(excede.excedeTope)
        assertEquals(-4.4, excede.disponibleUsd, 0.001)
    }

    @Test
    fun whatsapp_ordenaPorPasillosVenezolanos() {
        val items = listOf(
            ListaCompraItemEntity(30, "Detergente", "kg", 1.0, 5, 3.5, 3.5),
            ListaCompraItemEntity(20, "Pollo", "kg", 1.0, 3, 6.2, 6.2),
            ListaCompraItemEntity(1, "Cebolla", "kg", 1.0, 1, 1.8, 1.8)
        )
        val txt = PresupuestoMixtoCalculator.generarTextoWhatsApp("Quincena", items, 60.0, "MERC-1")
        val idxCarne = txt.indexOf("Carnicería/Charcutería")
        val idxVerduras = txt.indexOf("Verduras/Hortalizas")
        val idxLimpieza = txt.indexOf("Limpieza")
        assertTrue(idxCarne in 0 until idxVerduras)
        assertTrue(idxVerduras < idxLimpieza)
        assertTrue(txt.contains("Bs."))
    }
}
