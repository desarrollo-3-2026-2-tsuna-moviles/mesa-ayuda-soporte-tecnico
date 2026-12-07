package co.edu.univalle.plazos.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-33: con la seguridad activa, plazos-service exige token de Keycloak,
 * menos en GET /api/compromisos, que tiquetes-service llama sin usuario.
 */
@SpringBootTest(properties = {
        "seguridad.activa=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:1/certs",
        "spring.datasource.url=jdbc:h2:mem:plazos-seguridad;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class SeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void compromisosNoNecesitaToken() throws Exception {
        mockMvc.perform(get("/api/compromisos")
                        .param("categoria", "RED")
                        .param("prioridad", "ALTA"))
                .andExpect(status().isOk());
    }

    @Test
    void tableroSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/tablero"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tableroConTokenDeAgenteDevuelve200() throws Exception {
        mockMvc.perform(get("/api/tablero")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token.claim("realm_access", Map.of("roles", List.of("agente"))))))
                .andExpect(status().isOk());
    }

    // SCRUM-34: el solicitante no puede abrir el tablero
    @Test
    void tableroConTokenDeSolicitanteDevuelve403() throws Exception {
        mockMvc.perform(get("/api/tablero")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token
                                        .subject("solicitante1")
                                        .claim("realm_access", Map.of("roles", List.of("solicitante"))))))
                .andExpect(status().isForbidden());
    }

    // SCRUM-48 (RQ-03): editar tabla de compromisos solo para agente; solicitante -> 403, sin token -> 401
    @Test
    void editarCompromisosExigeRolAgenteYRegistraRechazos() throws Exception {
        mockMvc.perform(put("/api/compromisos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"horasRespuesta\":10}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/compromisos/1")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token
                                        .subject("solicitante1")
                                        .claim("realm_access", Map.of("roles", List.of("solicitante")))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"horasRespuesta\":10}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/compromisos/todos")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token
                                        .subject("solicitante1")
                                        .claim("realm_access", Map.of("roles", List.of("solicitante"))))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/compromisos/todos")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token
                                        .subject("agente1")
                                        .claim("realm_access", Map.of("roles", List.of("agente"))))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auditoria/rechazos")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token
                                        .subject("agente1")
                                        .claim("realm_access", Map.of("roles", List.of("agente"))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.usuario == 'solicitante1' && @.estado == 403)]").exists());
    }
}
