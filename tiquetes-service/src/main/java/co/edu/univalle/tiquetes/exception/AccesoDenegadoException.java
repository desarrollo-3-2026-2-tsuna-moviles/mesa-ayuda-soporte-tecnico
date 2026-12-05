package co.edu.univalle.tiquetes.exception;

/** SCRUM-34: el usuario tiene sesión, pero la matriz de autorización no le permite esta acción (403). */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
