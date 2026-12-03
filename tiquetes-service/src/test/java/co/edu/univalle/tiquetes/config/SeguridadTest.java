package co.edu.univalle.tiquetes.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-33: con la seguridad activa, la API exige un token de Keycloak.
 * jwt() simula un token ya validado, así no hace falta levantar Keycloak.
 */
@SpringBootTest(properties = {
        "seguridad.activa=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:1/certs",
        "spring.datasource.url=jdbc:h2:mem:tiquetes-seguridad;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class SeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/tiquetes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void conTokenValidoDevuelve200() throws Exception {
        mockMvc.perform(get("/api/tiquetes")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token.claim("realm_access", Map.of("roles", List.of("solicitante"))))))
                .andExpect(status().isOk());
    }

    @Test
    void laSesionMuestraElRolDeKeycloak() throws Exception {
        mockMvc.perform(get("/api/sesion")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token
                                        .subject("agente1")
                                        .claim("realm_access", Map.of("roles", List.of("agente"))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario").value("agente1"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_agente"));
    }

    @Test
    void healthNoNecesitaToken() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}
