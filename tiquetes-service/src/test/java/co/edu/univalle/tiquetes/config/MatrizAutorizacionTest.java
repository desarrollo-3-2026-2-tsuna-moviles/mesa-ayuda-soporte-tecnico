package co.edu.univalle.tiquetes.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-34: matriz de autorización de tiquetes-service.
 * - Solicitante: registra, ve solo lo suyo y cierra lo suyo si está RESUELTO.
 * - Agente: ve la bandeja, asigna, cambia estado y usa el diagnóstico.
 */
@SpringBootTest(properties = {
        "seguridad.activa=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:1/certs",
        "spring.datasource.url=jdbc:h2:mem:tiquetes-matriz;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class MatrizAutorizacionTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String REPORTE = """
            {"titulo":"Sin red","descripcion":"No hay internet en la oficina",
             "categoria":"RED","prioridad":"MEDIA"}
            """;

    /** Token simulado de Keycloak con el usuario y el rol indicados. */
    private JwtRequestPostProcessor usuario(String nombre, String rol) {
        return jwt().authorities(new KeycloakRolesConverter())
                .jwt(token -> token
                        .subject(nombre)
                        .claim("realm_access", Map.of("roles", List.of(rol))));
    }

    private String crearReporteComo(String solicitante) throws Exception {
        String respuesta = mockMvc.perform(post("/api/tiquetes")
                        .with(usuario(solicitante, "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return respuesta.split("\"numero\":")[1].split(",")[0];
    }

    private String estado(String estado) {
        return "{\"estado\":\"" + estado + "\"}";
    }

    // ---------- Solicitante ----------

    @Test
    void elSolicitanteRegistraYQuedaComoDuenio() throws Exception {
        mockMvc.perform(post("/api/tiquetes")
                        .with(usuario("solicitante1", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitante").value("solicitante1"));
    }

    @Test
    void elAgenteTambienPuedeRegistrarReportes() throws Exception {
        mockMvc.perform(post("/api/tiquetes")
                        .with(usuario("agente1", "agente"))
                        .contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitante").value("agente1"));
    }

    @Test
    void elSolicitanteSoloVeSusReportesEnLaLista() throws Exception {
        String mio = crearReporteComo("ana");
        String ajeno = crearReporteComo("beto");

        mockMvc.perform(get("/api/tiquetes").with(usuario("ana", "solicitante")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.numero == " + mio + ")]").exists())
                .andExpect(jsonPath("$.content[?(@.numero == " + ajeno + ")]").doesNotExist());
    }

    @Test
    void elSolicitanteNoPuedeAbrirElReporteDeOtroNiSeFiltranDatosYSeAudita() throws Exception {
        String ajeno = crearReporteComo("carla");

        String cuerpo403 = mockMvc.perform(get("/api/tiquetes/" + ajeno).with(usuario("dario", "solicitante")))
                .andExpect(status().isForbidden())
                .andReturn().getResponse().getContentAsString();

        // RQ-03: no filtrar datos del reporte ajeno en la respuesta de rechazo
        org.assertj.core.api.Assertions.assertThat(cuerpo403)
                .doesNotContain("Sin red")
                .doesNotContain("No hay internet");

        // Petición sin token responde 401
        mockMvc.perform(get("/api/tiquetes/" + ajeno))
                .andExpect(status().isUnauthorized());

        // Ambos intentos quedan en el registro de auditoría
        mockMvc.perform(get("/api/auditoria/rechazos").with(usuario("agente1", "agente")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.usuario == 'dario' && @.estado == 403)]").exists());
    }

    @Test
    void elSolicitanteNoPuedeAsignarNiVerElDiagnostico() throws Exception {
        String numero = crearReporteComo("solicitante1");

        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                        .with(usuario("solicitante1", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"agente\":\"agente1\",\"realizadoPor\":\"solicitante1\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/diagnostico/plazos").param("categoria", "RED").param("prioridad", "ALTA")
                        .with(usuario("solicitante1", "solicitante")))
                .andExpect(status().isForbidden());
    }

    @Test
    void elSolicitanteNoPuedeCerrarSiNoEstaResuelto() throws Exception {
        String numero = crearReporteComo("elena");

        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado")
                        .with(usuario("elena", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON).content(estado("CERRADO")))
                .andExpect(status().isConflict());
    }

    @Test
    void elSolicitanteSoloPuedeCerrarNoCambiarAOtroEstado() throws Exception {
        String numero = crearReporteComo("fabio");

        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado")
                        .with(usuario("fabio", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON).content(estado("EN_PROGRESO")))
                .andExpect(status().isForbidden());
    }

    // ---------- Agente ----------

    @Test
    void elAgenteVeLaBandejaCompleta() throws Exception {
        String deUno = crearReporteComo("gina");
        String deOtro = crearReporteComo("hugo");

        mockMvc.perform(get("/api/tiquetes").param("size", "100").with(usuario("agente1", "agente")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.numero == " + deUno + ")]").exists())
                .andExpect(jsonPath("$.content[?(@.numero == " + deOtro + ")]").exists());
    }

    @Test
    void flujoCompletoAgenteResuelveYSolicitanteCierra() throws Exception {
        String numero = crearReporteComo("ines");

        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                        .with(usuario("agente1", "agente"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"agente\":\"agente1\",\"realizadoPor\":\"agente1\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado")
                        .with(usuario("agente1", "agente"))
                        .contentType(MediaType.APPLICATION_JSON).content(estado("EN_PROGRESO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_PROGRESO"));

        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado")
                        .with(usuario("agente1", "agente"))
                        .contentType(MediaType.APPLICATION_JSON).content(estado("RESUELTO")))
                .andExpect(status().isOk());

        // Otro solicitante no puede cerrarlo
        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado")
                        .with(usuario("intruso", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON).content(estado("CERRADO")))
                .andExpect(status().isForbidden());

        // El dueño sí
        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado")
                        .with(usuario("ines", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON).content(estado("CERRADO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CERRADO"));
    }

    @Test
    void elAgenteNoPuedeSaltarseEstados() throws Exception {
        String numero = crearReporteComo("juan");

        // ABIERTO -> RESUELTO no se permite (primero se asigna)
        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado")
                        .with(usuario("agente1", "agente"))
                        .contentType(MediaType.APPLICATION_JSON).content(estado("RESUELTO")))
                .andExpect(status().isConflict());
    }
}
