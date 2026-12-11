package cl.oursour.backend;

import cl.oursour.backend.util.Validaciones;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidacionesTest {

    @Test
    void rutValido() {
        assertTrue(Validaciones.rutValido("12.345.678-5"));
        assertTrue(Validaciones.rutValido("11111111-1"));
        assertFalse(Validaciones.rutValido("12.345.678-9"));
        assertFalse(Validaciones.rutValido(""));
    }

    @Test
    void formatearRut() {
        assertEquals("12.345.678-5", Validaciones.formatearRut("123456785"));
    }

    @Test
    void idDesdeQr() {
        assertEquals(Long.valueOf(3), Validaciones.idDesdeQr("OURSOUR-P-3"));
        assertNull(Validaciones.idDesdeQr("https://google.com"));
    }
}
