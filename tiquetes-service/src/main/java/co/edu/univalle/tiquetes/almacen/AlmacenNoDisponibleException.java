package co.edu.univalle.tiquetes.almacen;

/** SCRUM-36: MinIO no respondió o rechazó la operación (503). */
public class AlmacenNoDisponibleException extends RuntimeException {

    public AlmacenNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
