package co.edu.univalle.tiquetes.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/** SCRUM-33: prueba unitaria del mapeo de roles de Keycloak (sin Spring ni red). */
class KeycloakRolesConverterTest {

    private final KeycloakRolesConverter convertidor = new KeycloakRolesConverter();

    private Jwt tokenCon(Map<String, Object> realmAccess) {
        Jwt.Builder token = Jwt.withTokenValue("token-de-prueba")
                .header("alg", "none")
                .claim("preferred_username", "usuario1");
        if (realmAccess != null) {
            token.claim("realm_access", realmAccess);
        }
        return token.build();
    }

    private List<String> nombres(Collection<GrantedAuthority> roles) {
        List<String> nombres = new ArrayList<>();
        for (GrantedAuthority rol : roles) {
            nombres.add(rol.getAuthority());
        }
        return nombres;
    }

    @Test
    void elRolAgenteQuedaComoRoleAgente() {
        Jwt token = tokenCon(Map.of("roles", List.of("agente", "offline_access", "uma_authorization")));

        List<String> roles = nombres(convertidor.convert(token));

        assertEquals(List.of("ROLE_agente"), roles);
    }

    @Test
    void elRolSolicitanteQuedaComoRoleSolicitante() {
        Jwt token = tokenCon(Map.of("roles", List.of("solicitante")));

        List<String> roles = nombres(convertidor.convert(token));

        assertEquals(List.of("ROLE_solicitante"), roles);
    }

    @Test
    void unTokenSinRolesNoTieneRoles() {
        Jwt token = tokenCon(null);

        assertTrue(convertidor.convert(token).isEmpty());
    }
}
