package co.edu.univalle.tiquetes.dto;

import co.edu.univalle.tiquetes.domain.Tiquete;
import java.time.LocalDateTime;

/** Lo que devuelve la API al consultar un reporte. */
public record TiqueteResponse(
        Long numero,
        String titulo,
        String descripcion,
        String categoria,
        String prioridad,
        String estado,
        LocalDateTime fechaCreacion,
        LocalDateTime vencimiento,
        String estadoPlazo,
        String responsable,
        String solicitante) {

    public static TiqueteResponse desde(Tiquete t) {
        return new TiqueteResponse(
                t.getId(),
                t.getTitulo(),
                t.getDescripcion(),
                t.getCategoria().name(),
                t.getPrioridad().name(),
                t.getEstado().name(),
                t.getFechaCreacion(),
                t.getVencimiento(),
                t.getEstadoPlazo() == null ? null : t.getEstadoPlazo().name(),
                t.getResponsable(),
                t.getSolicitante());
    }
}
