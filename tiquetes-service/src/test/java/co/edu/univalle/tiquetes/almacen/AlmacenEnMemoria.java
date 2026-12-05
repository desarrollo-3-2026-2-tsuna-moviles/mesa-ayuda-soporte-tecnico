package co.edu.univalle.tiquetes.almacen;

import java.util.HashMap;
import java.util.Map;

/** SCRUM-36: almacén falso para las pruebas; guarda las capturas en un mapa en memoria. */
public class AlmacenEnMemoria implements AlmacenCapturas {

    private final Map<String, byte[]> archivos = new HashMap<>();

    @Override
    public void guardar(String clave, byte[] contenido, String tipoContenido) {
        archivos.put(clave, contenido);
    }

    @Override
    public byte[] leer(String clave) {
        return archivos.get(clave);
    }

    public boolean existe(String clave) {
        return archivos.containsKey(clave);
    }
}
