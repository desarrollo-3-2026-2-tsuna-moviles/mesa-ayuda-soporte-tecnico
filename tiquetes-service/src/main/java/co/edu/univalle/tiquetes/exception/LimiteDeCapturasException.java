package co.edu.univalle.tiquetes.exception;

/** SCRUM-36: el reporte ya tiene el máximo de capturas (409). */
public class LimiteDeCapturasException extends RuntimeException {

    public LimiteDeCapturasException(String mensaje) {
        super(mensaje);
    }
}
