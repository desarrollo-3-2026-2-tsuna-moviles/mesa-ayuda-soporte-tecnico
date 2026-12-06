package co.edu.univalle.plazos.auditoria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.univalle.plazos.config.KeycloakRolesConverter;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** SCRUM-35 (RQ-03): plazos-service también registra cada 401 y 403. */
@SpringBootTest(properties = {
        "seguridad.activa=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:1/certs",
        "spring.datasource.url=jdbc:h2:mem:plazos-rechazos;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class RegistroRechazosTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IntentoRechazadoRepository repositorio;

    @Test
    void tableroSinTokenSeRegistraUn401() throws Exception {
        mockMvc.perform(get("/api/tablero"))
                .andExpect(status().isUnauthorized());

        IntentoRechazado intento = repositorio.findTop100ByOrderByIdDesc().get(0);
        assertEquals(401, intento.getCodigo());
        assertEquals("/api/tablero", intento.getEndpoint());
        assertNull(intento.getUsuario());
    }

    @Test
    void tableroConRolSolicitanteSeRegistraUn403() throws Exception {
        mockMvc.perform(get("/api/tablero")
                        .with(jwt().authorities(new KeycloakRolesConverter())
                                .jwt(token -> token
                                        .subject("solicitante1")
                                        .claim("realm_access", Map.of("roles", List.of("solicitante"))))))
                .andExpect(status().isForbidden());

        IntentoRechazado intento = repositorio.findTop100ByOrderByIdDesc().get(0);
        assertEquals(403, intento.getCodigo());
        assertEquals("GET", intento.getMetodo());
        assertEquals("solicitante1", intento.getUsuario());
    }
}
