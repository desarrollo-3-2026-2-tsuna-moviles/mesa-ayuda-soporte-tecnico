package co.edu.univalle.tiquetes.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Criterio de RF-01: el reporte queda con sus campos llenos y número único. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:tiquetes-rf01;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TiqueteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String REPORTE = """
            {"titulo":"No prende el PC","descripcion":"El equipo de la sala 2 no enciende",
             "categoria":"HARDWARE","prioridad":"ALTA"}
            """;

    @Test
    void registrarReporteAsignaNumeroFechaYEstado() throws Exception {
        mockMvc.perform(post("/api/tiquetes").contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").isNumber())
                .andExpect(jsonPath("$.titulo").value("No prende el PC"))
                .andExpect(jsonPath("$.categoria").value("HARDWARE"))
                .andExpect(jsonPath("$.prioridad").value("ALTA"))
                .andExpect(jsonPath("$.estado").value("ABIERTO"))
                .andExpect(jsonPath("$.fechaCreacion").exists());
    }

    @Test
    void dosReportesTienenNumerosDistintos() throws Exception {
        String r1 = mockMvc.perform(post("/api/tiquetes").contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andReturn().getResponse().getContentAsString();
        String r2 = mockMvc.perform(post("/api/tiquetes").contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertNotEquals(
                r1.split("\"numero\":")[1].split(",")[0],
                r2.split("\"numero\":")[1].split(",")[0]);
    }

    @Test
    void reporteSinTituloDevuelve400() throws Exception {
        String sinTitulo = """
                {"titulo":"","descripcion":"algo","categoria":"RED","prioridad":"BAJA"}
                """;
        mockMvc.perform(post("/api/tiquetes").contentType(MediaType.APPLICATION_JSON).content(sinTitulo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El título es obligatorio"));
    }

    @Test
    void reporteQueNoExisteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/tiquetes/99999"))
                .andExpect(status().isNotFound());
    }
}
