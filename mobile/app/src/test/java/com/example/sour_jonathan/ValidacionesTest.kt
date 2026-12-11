package com.example.sour_jonathan

import com.example.sour_jonathan.model.Receta
import com.example.sour_jonathan.util.CodigoQr
import com.example.sour_jonathan.util.Compatibilidad
import com.example.sour_jonathan.util.Formato
import com.example.sour_jonathan.util.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas unitarias: se ejecutan en el computador, sin emulador
class ValidacionesTest {

    @Test
    fun rutValido() {
        assertTrue(Validaciones.rutValido("19.345.221-3"))
        assertTrue(Validaciones.rutValido("12345678-5"))
        assertTrue(Validaciones.rutValido("11.111.111-1"))
    }

    @Test
    fun rutInvalido() {
        assertFalse(Validaciones.rutValido("19.345.221-K"))
        assertFalse(Validaciones.rutValido("abc"))
        assertFalse(Validaciones.rutValido(""))
    }

    @Test
    fun formatearRut() {
        assertEquals("19.345.221-3", Validaciones.formatearRut("193452213"))
    }

    @Test
    fun correo() {
        assertTrue(Validaciones.correoValido("jonathan@correo.cl"))
        assertFalse(Validaciones.correoValido("jonathan.correo.cl"))
    }

    @Test
    fun precioConPuntos() {
        assertEquals("$4.990", Formato.precio(4990))
        assertEquals("$13.470", Formato.precio(13470))
    }

    @Test
    fun lecturaQr() {
        assertEquals(3, CodigoQr.extraerIdProducto("OURSOUR-P-3"))
        assertEquals("OURSOUR-P-1", CodigoQr.textoParaProducto(1))
        assertNull(CodigoQr.extraerIdProducto("https://google.com"))
    }

    @Test
    fun recetasCompatibles() {
        val pisco = Receta(1, "Pisco Sour", "", "paso", 1, "1,4")
        val vodka = Receta(2, "Vodka Fizz", "", "paso", 2, "3,5")
        val ron = Receta(3, "Ron", "", "paso", 3, "2,6")

        // El usuario tiene Pisco (1), Limón (4) y Vodka (3)
        val resultado = Compatibilidad.calcular(listOf(vodka, pisco, ron), listOf(1, 4, 3))

        assertEquals(2, resultado.size)                    // Ron no aparece
        assertEquals("Pisco Sour", resultado[0].receta.titulo) // la 100% va primero
        assertTrue(resultado[0].esCompleta())
        assertFalse(resultado[1].esCompleta())
    }
}
