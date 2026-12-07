package co.edu.univalle.tiquetes.evento;

import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Tiquete;
import java.time.LocalDateTime;

/**
 * Evento asíncrono publicado en RabbitMQ cuando un reporte cambia de estado (RF-06).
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

    public static TiqueteCambioDeEstado desde(
            Tiquete tiquete,
            EstadoTiquete estadoAnterior,
            LocalDateTime fechaCambio) {
        return new TiqueteCambioDeEstado(
                tiquete.getId(),
                estadoAnterior != null ? estadoAnterior.name() : null,
                tiquete.getEstado().name(),
                tiquete.getCategoria().name(),
                tiquete.getPrioridad().name(),
                tiquete.getVencimiento(),
                fechaCambio);
    }
}
