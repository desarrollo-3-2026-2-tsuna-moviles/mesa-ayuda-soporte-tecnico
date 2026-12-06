package co.edu.univalle.tiquetes.auditoria;

import java.time.LocalDateTime;

/** SCRUM-35: un intento rechazado tal como lo devuelve la API. */
public record IntentoRechazadoResponse(
        LocalDateTime fecha,
        String usuario,
        String metodo,
        String endpoint,
        int codigo) {

    public static IntentoRechazadoResponse desde(IntentoRechazado i) {
        return new IntentoRechazadoResponse(i.getFecha(), i.getUsuario(), i.getMetodo(), i.getEndpoint(), i.getCodigo());
    }
}
