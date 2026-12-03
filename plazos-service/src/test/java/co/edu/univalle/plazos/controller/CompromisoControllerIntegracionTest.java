package co.edu.univalle.plazos.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-32: pruebas de integración de GET /api/compromisos con MockMvc y H2.
 * Completa a CompromisoControllerTest con más combinaciones y errores.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:plazos-compromisos;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class CompromisoControllerIntegracionTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void hardwareCriticaTieneSeisHoras() throws Exception {
        // HARDWARE = 24 h en MEDIA; CRITICA es 1/4 -> 6 h (DatosIniciales)
        mockMvc.perform(get("/api/compromisos")
                        .param("categoria", "HARDWARE")
                        .param("prioridad", "CRITICA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoria").value("HARDWARE"))
                .andExpect(jsonPath("$.prioridad").value("CRITICA"))
                .andExpect(jsonPath("$.horasRespuesta").value(6));
    }

    @Test
    void otroBajaTieneNoventaYSeisHoras() throws Exception {
        // OTRO = 48 h en MEDIA; BAJA es el doble -> 96 h
        mockMvc.perform(get("/api/compromisos")
                        .param("categoria", "OTRO")
                        .param("prioridad", "BAJA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horasRespuesta").value(96));
    }

    @Test
    void faltaLaPrioridadDevuelve400() throws Exception {
        mockMvc.perform(get("/api/compromisos")
                        .param("categoria", "RED"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }

    @Test
    void prioridadQueNoExisteDevuelve400() throws Exception {
        mockMvc.perform(get("/api/compromisos")
                        .param("categoria", "RED")
                        .param("prioridad", "URGENTISIMA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }
}
