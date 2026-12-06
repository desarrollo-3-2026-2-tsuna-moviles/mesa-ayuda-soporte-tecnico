package co.edu.univalle.tiquetes.auditoria;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * SCRUM-35: petición sin token o con token inválido (401).
 * Registra el intento y responde igual que Spring: 401 sin cuerpo.
 */
@Component
public class RechazoNoAutenticado implements AuthenticationEntryPoint {

    private final RegistroRechazos registro;
    private final BearerTokenAuthenticationEntryPoint respuestaNormal = new BearerTokenAuthenticationEntryPoint();

    public RechazoNoAutenticado(RegistroRechazos registro) {
        this.registro = registro;
    }

    @Override
    public void commence(HttpServletRequest peticion, HttpServletResponse respuesta,
            AuthenticationException error) throws IOException {
        registro.registrar(peticion, null, HttpServletResponse.SC_UNAUTHORIZED);
        respuestaNormal.commence(peticion, respuesta, error);
    }
}
