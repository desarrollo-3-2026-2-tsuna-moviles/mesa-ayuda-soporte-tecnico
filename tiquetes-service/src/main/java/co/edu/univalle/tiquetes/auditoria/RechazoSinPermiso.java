package co.edu.univalle.tiquetes.auditoria;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * SCRUM-35: el usuario tiene token, pero su rol no le permite el endpoint (403).
 * Registra el intento y responde igual que Spring: 403 sin cuerpo.
 */
@Component
public class RechazoSinPermiso implements AccessDeniedHandler {

    private final RegistroRechazos registro;
    private final BearerTokenAccessDeniedHandler respuestaNormal = new BearerTokenAccessDeniedHandler();

    public RechazoSinPermiso(RegistroRechazos registro) {
        this.registro = registro;
    }

    @Override
    public void handle(HttpServletRequest peticion, HttpServletResponse respuesta,
            AccessDeniedException error) throws IOException {
        Authentication usuario = SecurityContextHolder.getContext().getAuthentication();
        String nombre = usuario == null ? null : usuario.getName();
        registro.registrar(peticion, nombre, HttpServletResponse.SC_FORBIDDEN);
        respuestaNormal.handle(peticion, respuesta, error);
    }
}
