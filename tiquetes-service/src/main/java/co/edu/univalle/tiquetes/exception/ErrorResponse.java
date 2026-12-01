package co.edu.univalle.tiquetes.exception;

import java.time.LocalDateTime;

/** Cuerpo único de error que devuelve el manejador global. */
public record ErrorResponse(int estado, String error, String mensaje, LocalDateTime fecha) {

    public ErrorResponse(int estado, String error, String mensaje) {
        this(estado, error, mensaje, LocalDateTime.now());
    }
}
