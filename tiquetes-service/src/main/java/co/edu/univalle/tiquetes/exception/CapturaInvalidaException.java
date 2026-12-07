package co.edu.univalle.tiquetes.exception;

/** SCRUM-36: el archivo no es una imagen permitida o está vacío (400). */
public class CapturaInvalidaException extends RuntimeException {

    public CapturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
