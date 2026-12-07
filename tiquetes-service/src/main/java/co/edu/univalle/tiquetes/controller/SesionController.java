package co.edu.univalle.tiquetes.controller;

import co.edu.univalle.tiquetes.dto.SesionResponse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SCRUM-33: muestra quién está autenticado y con qué roles.
 * Sirve para comprobar que el token de Keycloak se lee bien.
 */
@RestController
@RequestMapping("/api/sesion")
public class SesionController {

    // GET /api/sesion   (con Authorization: Bearer <token>)
    @GetMapping
    public SesionResponse sesion(Authentication autenticacion) {
        if (autenticacion == null) {
            return new SesionResponse("anonimo", new ArrayList<>());
        }
        List<String> roles = new ArrayList<>();
        for (GrantedAuthority rol : autenticacion.getAuthorities()) {
            roles.add(rol.getAuthority());
        }
        return new SesionResponse(autenticacion.getName(), roles);
    }
}
