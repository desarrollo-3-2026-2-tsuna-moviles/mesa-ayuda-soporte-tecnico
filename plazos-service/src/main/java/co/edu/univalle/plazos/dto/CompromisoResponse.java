package co.edu.univalle.plazos.dto;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Compromiso;
import co.edu.univalle.plazos.domain.Prioridad;

/** Lo que plazos-service le entrega a tiquetes-service (ver docs/contrato-plazos.md). */
public record CompromisoResponse(Categoria categoria, Prioridad prioridad, int horasRespuesta) {

    public static CompromisoResponse desde(Compromiso compromiso) {
        return new CompromisoResponse(
                compromiso.getCategoria(),
                compromiso.getPrioridad(),
                compromiso.getHorasRespuesta());
    }
}
