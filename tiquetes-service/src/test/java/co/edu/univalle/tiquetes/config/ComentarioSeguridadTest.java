package co.edu.univalle.tiquetes.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
 * SCRUM-29 (RF-08): reglas de autorización sobre comentarios.
 * - Solicitante: solo comenta y consulta sus propios reportes (403 en ajenos).
 * - Agente: comenta y consulta cualquier reporte.
 */
@SpringBootTest(properties = {
        "seguridad.activa=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:1/certs",
        "spring.datasource.url=jdbc:h2:mem:tiquetes-comentarios-seg;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ComentarioSeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    private JwtRequestPostProcessor usuario(String nombre, String rol) {
        return jwt().authorities(new KeycloakRolesConverter())
                .jwt(token -> token
                        .subject(nombre)
                        .claim("realm_access", Map.of("roles", List.of(rol))));
    }

    private String crearReporteComo(String solicitante) throws Exception {
        String respuesta = mockMvc.perform(post("/api/tiquetes")
                        .with(usuario(solicitante, "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Sin red","descripcion":"No hay internet en la oficina",
                                 "categoria":"RED","prioridad":"MEDIA"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return respuesta.split("\"numero\":")[1].split(",")[0];
    }

    @Test
    void solicitanteComentaLoSuyoPeroRecibe403EnReporteAjeno() throws Exception {
        String numero = crearReporteComo("ana");

        mockMvc.perform(post("/api/tiquetes/" + numero + "/comentarios")
                        .with(usuario("ana", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"Adjunto más detalle\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autor").value("ana"));

        mockMvc.perform(get("/api/tiquetes/" + numero + "/comentarios")
                        .with(usuario("ana", "solicitante")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].autor").value("ana"));

        mockMvc.perform(post("/api/tiquetes/" + numero + "/comentarios")
                        .with(usuario("intruso", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"Intento comentar\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/tiquetes/" + numero + "/comentarios")
                        .with(usuario("intruso", "solicitante")))
                .andExpect(status().isForbidden());
    }

    @Test
    void agentePuedeComentarYConsultarCualquierReporte() throws Exception {
        String numero = crearReporteComo("beto");

        mockMvc.perform(post("/api/tiquetes/" + numero + "/comentarios")
                        .with(usuario("agente1", "agente"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"Revisando el caso\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autor").value("agente1"));

        mockMvc.perform(get("/api/tiquetes/" + numero + "/comentarios")
                        .with(usuario("agente1", "agente")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].autor").value("agente1"));
    }
}
