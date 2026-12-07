package co.edu.univalle.tiquetes.exception;

/** SCRUM-34: el reporte no puede pasar del estado actual al estado pedido (409). */
public class CambioDeEstadoInvalidoException extends RuntimeException {

    public CambioDeEstadoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
