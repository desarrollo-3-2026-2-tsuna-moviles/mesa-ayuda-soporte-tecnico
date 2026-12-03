package co.edu.univalle.tiquetes.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias puras: sin Spring, sin base de datos, sin red ni contenedores.
 */
class CalculadoraVencimientoTest {

    private final CalculadoraVencimiento calculadora = new CalculadoraVencimiento();

    @Test
    void sumaLasHorasDeRespuestaALaFechaDeCreacion() {
        LocalDateTime creacion = LocalDateTime.of(2026, 12, 1, 8, 0);

        LocalDateTime vencimiento = calculadora.calcularVencimiento(creacion, 4);

        assertEquals(LocalDateTime.of(2026, 12, 1, 12, 0), vencimiento);
    }

    @Test
    void elVencimientoPuedePasarAlDiaSiguiente() {
        LocalDateTime creacion = LocalDateTime.of(2026, 12, 1, 22, 0);

        LocalDateTime vencimiento = calculadora.calcularVencimiento(creacion, 24);

        assertEquals(LocalDateTime.of(2026, 12, 2, 22, 0), vencimiento);
    }

    @Test
    void fallaSiLasHorasSonCeroONegativas() {
        LocalDateTime creacion = LocalDateTime.of(2026, 12, 1, 8, 0);

        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularVencimiento(creacion, 0));
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularVencimiento(creacion, -5));
    }

    @Test
    void fallaSiLaFechaDeCreacionEsNula() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularVencimiento(null, 4));
    }

    @Test
    void noEstaVencidoAntesDeLaFechaLimite() {
        LocalDateTime vencimiento = LocalDateTime.of(2026, 12, 1, 12, 0);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 1, 11, 59);

        assertFalse(calculadora.estaVencido(vencimiento, ahora));
    }

    @Test
    void estaVencidoDespuesDeLaFechaLimite() {
        LocalDateTime vencimiento = LocalDateTime.of(2026, 12, 1, 12, 0);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 1, 12, 1);

        assertTrue(calculadora.estaVencido(vencimiento, ahora));
    }
}
