package co.edu.univalle.plazos.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias puras de la capa de dominio de plazos-service (RQ-02).
 */
class CompromisoYEntradaTest {

    @Test
    void compromisoGuardaYActualizaHoras() {
        Compromiso c = new Compromiso(Categoria.RED, Prioridad.ALTA, 8);

        assertThat(c.getCategoria()).isEqualTo(Categoria.RED);
        assertThat(c.getPrioridad()).isEqualTo(Prioridad.ALTA);
        assertThat(c.getHorasRespuesta()).isEqualTo(8);

        c.setHorasRespuesta(12);
        assertThat(c.getHorasRespuesta()).isEqualTo(12);
    }

    @Test
    void entradaTableroGuardaNumeroVencimientoYEstado() {
        LocalDateTime vence = LocalDateTime.of(2026, 12, 7, 15, 0);
        EntradaTablero e = new EntradaTablero();
        e.setNumeroTiquete(99L);
        e.setVencimiento(vence);
        e.setEstadoTiquete("ASIGNADO");

        assertThat(e.getNumeroTiquete()).isEqualTo(99L);
        assertThat(e.getVencimiento()).isEqualTo(vence);
        assertThat(e.getEstadoTiquete()).isEqualTo("ASIGNADO");
    }
}
