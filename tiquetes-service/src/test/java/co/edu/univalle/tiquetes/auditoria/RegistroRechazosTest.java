package co.edu.univalle.tiquetes.auditoria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.univalle.tiquetes.config.KeycloakRolesConverter;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-35 (RQ-03): cada petición rechazada (401 o 403) queda registrada con
 * hora, usuario y endpoint, y la respuesta no trae datos del recurso.
 */
@SpringBootTest(properties = {
        "seguridad.activa=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:1/certs",
        "spring.datasource.url=jdbc:h2:mem:tiquetes-rechazos;DB_CLOSE_DELAY=-1",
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

    private JwtRequestPostProcessor usuario(String nombre, String rol) {
        return jwt().authorities(new KeycloakRolesConverter())
                .jwt(token -> token
                        .subject(nombre)
                        .claim("realm_access", Map.of("roles", List.of(rol))));
    }

    /** El rechazo más reciente que se guardó. */
    private IntentoRechazado ultimoRechazo() {
        return repositorio.findTop100ByOrderByIdDesc().get(0);
    }

    @Test
    void sinTokenSeRegistraUn401() throws Exception {
        mockMvc.perform(get("/api/tiquetes"))
                .andExpect(status().isUnauthorized());

        IntentoRechazado intento = ultimoRechazo();
        assertEquals(401, intento.getCodigo());
        assertEquals("GET", intento.getMetodo());
        assertEquals("/api/tiquetes", intento.getEndpoint());
        assertNull(intento.getUsuario());
    }

    @Test
    void rolSinPermisoSeRegistraUn403ConElUsuario() throws Exception {
        mockMvc.perform(put("/api/tiquetes/1/asignacion")
                        .with(usuario("solicitante1", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"agente\":\"agente1\",\"realizadoPor\":\"solicitante1\"}"))
                .andExpect(status().isForbidden());

        IntentoRechazado intento = ultimoRechazo();
        assertEquals(403, intento.getCodigo());
        assertEquals("PUT", intento.getMetodo());
        assertEquals("/api/tiquetes/1/asignacion", intento.getEndpoint());
        assertEquals("solicitante1", intento.getUsuario());
    }

    @Test
    void reporteAjenoSeRegistraYLaRespuestaNoTraeDatosDelReporte() throws Exception {
        String respuesta = mockMvc.perform(post("/api/tiquetes")
                        .with(usuario("duenio", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Clave del wifi secreta","descripcion":"Detalle privado del reporte",
                                 "categoria":"RED","prioridad":"BAJA"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String numero = respuesta.split("\"numero\":")[1].split(",")[0];

        String cuerpo = mockMvc.perform(get("/api/tiquetes/" + numero).with(usuario("curioso", "solicitante")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("No tienes permiso para acceder a este recurso"))
                .andReturn().getResponse().getContentAsString();

        assertFalse(cuerpo.contains("Clave del wifi"));
        assertFalse(cuerpo.contains("Detalle privado"));

        IntentoRechazado intento = ultimoRechazo();
        assertEquals(403, intento.getCodigo());
        assertEquals("curioso", intento.getUsuario());
        assertEquals("/api/tiquetes/" + numero, intento.getEndpoint());
    }

    @Test
    void elAgentePuedeConsultarLosRechazos() throws Exception {
        mockMvc.perform(get("/api/tiquetes"));   // genera al menos un 401

        mockMvc.perform(get("/api/auditoria/rechazos").with(usuario("agente1", "agente")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").exists())
                .andExpect(jsonPath("$[0].endpoint").exists());
    }

    @Test
    void elSolicitanteNoPuedeConsultarLosRechazos() throws Exception {
        mockMvc.perform(get("/api/auditoria/rechazos").with(usuario("solicitante1", "solicitante")))
                .andExpect(status().isForbidden());
    }
}
