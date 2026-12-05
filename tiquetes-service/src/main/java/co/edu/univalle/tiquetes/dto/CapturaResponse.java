package co.edu.univalle.tiquetes.dto;

import co.edu.univalle.tiquetes.domain.Captura;
import java.time.LocalDateTime;

/** SCRUM-36 (RF-02): datos de una captura y la dirección para descargarla. */
public record CapturaResponse(
        Long id,
        String nombreArchivo,
        String tipoContenido,
        long tamano,
        LocalDateTime fecha,
        String urlDescarga) {

    public static CapturaResponse desde(Captura c) {
        return new CapturaResponse(
                c.getId(),
                c.getNombreArchivo(),
                c.getTipoContenido(),
                c.getTamano(),
                c.getFecha(),
                "/api/tiquetes/" + c.getTiquete().getId() + "/capturas/" + c.getId());
    }
}
