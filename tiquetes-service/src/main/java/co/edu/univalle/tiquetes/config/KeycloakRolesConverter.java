package co.edu.univalle.tiquetes.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * SCRUM-33: convierte los roles del token de Keycloak en roles de Spring.
 *
 * Keycloak guarda los roles del reino así:
 *   "realm_access": { "roles": ["agente", "offline_access", ...] }
 *
 * Solo se toman los roles del proyecto (solicitante y agente) y se les
 * pone el prefijo ROLE_ para poder usar hasRole("agente") más adelante.
 */
public class KeycloakRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final List<String> ROLES_DEL_PROYECTO = List.of("solicitante", "agente");

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        List<GrantedAuthority> roles = new ArrayList<>();

        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null) {
            return roles;
        }

        Object lista = realmAccess.get("roles");
        if (!(lista instanceof Collection)) {
            return roles;
        }

        for (Object rol : (Collection<?>) lista) {
            String nombre = String.valueOf(rol);
            if (ROLES_DEL_PROYECTO.contains(nombre)) {
                roles.add(new SimpleGrantedAuthority("ROLE_" + nombre));
            }
        }
        return roles;
    }
}
