package co.edu.univalle.tiquetes.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-32: pruebas de integración de GET /api/diagnostico/plazos con MockMvc y H2.
 * En las pruebas plazos-service apunta a un puerto vacío (ver test/resources/application.yml).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:tiquetes-diagnostico;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class DiagnosticoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void conPlazosCaidoDevuelve503ConMensaje() throws Exception {
        mockMvc.perform(get("/api/diagnostico/plazos")
                        .param("categoria", "RED")
                        .param("prioridad", "ALTA"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.estado").value(503))
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void sinCategoriaDevuelve400() throws Exception {
        mockMvc.perform(get("/api/diagnostico/plazos")
                        .param("prioridad", "ALTA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }
}
