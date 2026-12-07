package co.edu.univalle.tiquetes.dto;

import co.edu.univalle.tiquetes.domain.HistorialAsignacion;
import java.time.LocalDateTime;

/** RF-05: una entrada del historial tal como la devuelve la API. */
public record HistorialAsignacionResponse(
        String realizadoPor,
        String responsableAnterior,
        String responsableNuevo,
        String estadoAnterior,
        LocalDateTime fecha,
        String motivo) {

    public static HistorialAsignacionResponse desde(HistorialAsignacion h) {
        return new HistorialAsignacionResponse(
                h.getRealizadoPor(),
                h.getResponsableAnterior(),
                h.getResponsableNuevo(),
                h.getEstadoAnterior().name(),
                h.getFecha(),
                h.getMotivo());
    }
}
