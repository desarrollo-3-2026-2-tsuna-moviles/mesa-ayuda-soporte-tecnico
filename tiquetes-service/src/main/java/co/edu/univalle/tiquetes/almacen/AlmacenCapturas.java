package co.edu.univalle.tiquetes.almacen;

/**
 * SCRUM-36 (RF-02): dónde se guardan los archivos de las capturas.
 * En producción es MinIO (S3); en las pruebas se usa uno en memoria.
 */
public interface AlmacenCapturas {

    /** Guarda el archivo con esa clave. */
    void guardar(String clave, byte[] contenido, String tipoContenido);

    /** Devuelve el archivo guardado con esa clave. */
    byte[] leer(String clave);
}
