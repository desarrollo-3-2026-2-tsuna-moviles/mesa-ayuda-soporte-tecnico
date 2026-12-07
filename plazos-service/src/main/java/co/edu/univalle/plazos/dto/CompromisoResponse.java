package co.edu.univalle.plazos.dto;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Compromiso;
import co.edu.univalle.plazos.domain.Prioridad;

/** Lo que plazos-service le entrega a tiquetes-service (ver docs/contrato-plazos.md) y al panel de compromisos. */
public record CompromisoResponse(Long id, Categoria categoria, Prioridad prioridad, int horasRespuesta) {

    public static CompromisoResponse desde(Compromiso compromiso) {
        return new CompromisoResponse(
                compromiso.getId(),
                compromiso.getCategoria(),
                compromiso.getPrioridad(),
                compromiso.getHorasRespuesta());
    }
}
