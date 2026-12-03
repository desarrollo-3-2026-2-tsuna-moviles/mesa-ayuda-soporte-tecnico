package co.edu.univalle.tiquetes.exception;

/** RF-05: la asignación no se puede hacer (reporte cerrado o mismo responsable). */
public class AsignacionInvalidaException extends RuntimeException {

    public AsignacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
