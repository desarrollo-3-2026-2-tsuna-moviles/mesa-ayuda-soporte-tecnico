package co.edu.univalle.tiquetes.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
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

/** SCRUM-50: solo el solicitante dueño del reporte puede reabrirlo. */
@SpringBootTest(properties = {
        "seguridad.activa=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:1/certs",
        "spring.datasource.url=jdbc:h2:mem:tiquetes-reapertura-seguridad;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ReaperturaSeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    private JwtRequestPostProcessor usuario(String nombre, String rol) {
        return jwt().authorities(new KeycloakRolesConverter())
                .jwt(token -> token
                        .subject(nombre)
                        .claim("realm_access", Map.of("roles", List.of(rol))));
    }

    private void estado(String numero, String estado, JwtRequestPostProcessor quien) throws Exception {
        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado").with(quien)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"" + estado + "\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void soloElDuenioPuedeReabrir() throws Exception {
        // El dueño registra, el agente lo atiende y lo resuelve, el dueño lo cierra
        String respuesta = mockMvc.perform(post("/api/tiquetes").with(usuario("laura", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"VPN caída","descripcion":"No conecta la VPN",
                                 "categoria":"RED","prioridad":"ALTA"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String numero = respuesta.split("\"numero\":")[1].split(",")[0];

        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion").with(usuario("agente1", "agente"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"agente\":\"agente1\",\"realizadoPor\":\"agente1\"}"))
                .andExpect(status().isOk());
        estado(numero, "EN_PROGRESO", usuario("agente1", "agente"));
        estado(numero, "RESUELTO", usuario("agente1", "agente"));
        estado(numero, "CERRADO", usuario("laura", "solicitante"));

        String cuerpo = "{\"motivo\":\"La VPN volvió a caerse\"}";

        // Otro solicitante: 403
        mockMvc.perform(put("/api/tiquetes/" + numero + "/reapertura").with(usuario("pedro", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isForbidden());

        // El agente no reabre: 403
        mockMvc.perform(put("/api/tiquetes/" + numero + "/reapertura").with(usuario("agente1", "agente"))
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isForbidden());

        // El dueño sí
        mockMvc.perform(put("/api/tiquetes/" + numero + "/reapertura").with(usuario("laura", "solicitante"))
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADO"));
    }
}
