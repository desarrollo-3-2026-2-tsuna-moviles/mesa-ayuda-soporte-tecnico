package co.edu.univalle.plazos.evento;

import java.time.LocalDateTime;

/**
 * Evento asíncrono publicado por tiquetes-service en cada cambio de estado (RF-06).
 * Contrato: docs/contrato-plazos.md sección 3.
 */
public record TiqueteCambioDeEstado(
        Long tiqueteId,
        String estadoAnterior,
        String estadoNuevo,
        String categoria,
        String prioridad,
        LocalDateTime vencimiento,
        LocalDateTime fechaCambio) {
}
