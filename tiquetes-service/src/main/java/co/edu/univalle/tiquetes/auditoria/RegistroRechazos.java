package co.edu.univalle.tiquetes.auditoria;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * SCRUM-35 (RQ-03): guarda cada petición rechazada (401 o 403).
 * Si no se puede guardar, solo se escribe en el log: el registro nunca
 * debe cambiar la respuesta que recibe el usuario.
 */
@Service
public class RegistroRechazos {

    private static final Logger log = LoggerFactory.getLogger(RegistroRechazos.class);

    private final IntentoRechazadoRepository repositorio;

    public RegistroRechazos(IntentoRechazadoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void registrar(HttpServletRequest peticion, String usuario, int codigo) {
        String metodo = peticion.getMethod();
        // Solo la ruta, sin los parámetros, para no guardar datos de la consulta
        String endpoint = peticion.getRequestURI();

        log.warn("Petición rechazada {}: {} {} usuario={}", codigo, metodo, endpoint, usuario);
        try {
            repositorio.save(new IntentoRechazado(LocalDateTime.now(), usuario, metodo, endpoint, codigo));
        } catch (RuntimeException ex) {
            log.error("No se pudo guardar el intento rechazado", ex);
        }
    }
}
