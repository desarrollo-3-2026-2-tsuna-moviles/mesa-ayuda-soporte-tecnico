package co.edu.univalle.tiquetes.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

/**
 * SCRUM-34: datos del usuario que hace la petición, sacados del token de Keycloak.
 * Con la seguridad desactivada (pruebas) el usuario es anónimo y no se filtra nada.
 */
public final class UsuarioActual {

    private UsuarioActual() {
    }

    /** Nombre del usuario (preferred_username) o null si es anónimo. */
    public static String nombre(Authentication autenticacion) {
        if (autenticacion == null || autenticacion instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return autenticacion.getName();
    }

    public static boolean tieneRol(Authentication autenticacion, String rol) {
        if (autenticacion == null) {
            return false;
        }
        for (GrantedAuthority permiso : autenticacion.getAuthorities()) {
            if (permiso.getAuthority().equals("ROLE_" + rol)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Si el usuario es solo solicitante, devuelve su nombre: solo puede ver sus reportes.
     * Si es agente (o la seguridad está desactivada), devuelve null: ve todos.
     */
    public static String soloReportesDe(Authentication autenticacion) {
        if (tieneRol(autenticacion, "solicitante") && !tieneRol(autenticacion, "agente")) {
            return nombre(autenticacion);
        }
        return null;
    }
}
