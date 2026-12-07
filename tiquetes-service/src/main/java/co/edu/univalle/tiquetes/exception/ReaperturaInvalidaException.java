package co.edu.univalle.tiquetes.exception;

/** SCRUM-50: el reporte no se puede reabrir (no está cerrado o pasaron más de 3 días) (409). */
public class ReaperturaInvalidaException extends RuntimeException {

    public ReaperturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
