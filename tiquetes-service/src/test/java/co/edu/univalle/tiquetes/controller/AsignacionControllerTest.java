package co.edu.univalle.tiquetes.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Criterio de RF-05: tras dos reasignaciones hay tres entradas en orden y el responsable es el último. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:tiquetes-rf05;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class AsignacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String REPORTE = """
            {"titulo":"Sin internet","descripcion":"No hay red en la sala 3",
             "categoria":"RED","prioridad":"MEDIA"}
            """;

    /** Crea un reporte y devuelve su número. */
    private String crearReporte() throws Exception {
        String respuesta = mockMvc.perform(post("/api/tiquetes")
                        .contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return respuesta.split("\"numero\":")[1].split(",")[0];
    }

    private String cuerpo(String agente, String realizadoPor) {
        return "{\"agente\":\"" + agente + "\",\"realizadoPor\":\"" + realizadoPor + "\"}";
    }

    @Test
    void tomarReporteLoDejaAsignado() throws Exception {
        String numero = crearReporte();

        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("agente1", "agente1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responsable").value("agente1"))
                .andExpect(jsonPath("$.estado").value("ASIGNADO"));
    }

    @Test
    void dosReasignacionesDejanTresEntradasEnOrden() throws Exception {
        String numero = crearReporte();

        // 1) agente1 toma el reporte, 2) lo pasa a agente2, 3) agente2 lo pasa a agente3
        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo("agente1", "agente1")))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo("agente2", "agente1")))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo("agente3", "agente2")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/tiquetes/" + numero + "/historial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].realizadoPor").value("agente1"))
                .andExpect(jsonPath("$[0].responsableAnterior").doesNotExist())
                .andExpect(jsonPath("$[0].responsableNuevo").value("agente1"))
                .andExpect(jsonPath("$[0].estadoAnterior").value("ABIERTO"))
                .andExpect(jsonPath("$[0].fecha").exists())
                .andExpect(jsonPath("$[1].responsableAnterior").value("agente1"))
                .andExpect(jsonPath("$[1].responsableNuevo").value("agente2"))
                .andExpect(jsonPath("$[1].estadoAnterior").value("ASIGNADO"))
                .andExpect(jsonPath("$[2].realizadoPor").value("agente2"))
                .andExpect(jsonPath("$[2].responsableAnterior").value("agente2"))
                .andExpect(jsonPath("$[2].responsableNuevo").value("agente3"));

        mockMvc.perform(get("/api/tiquetes/" + numero))
                .andExpect(jsonPath("$.responsable").value("agente3"));
    }

    @Test
    void asignarAlMismoAgenteDevuelve409() throws Exception {
        String numero = crearReporte();
        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo("agente1", "agente1")))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("agente1", "agente1")))
                .andExpect(status().isConflict());
    }

    @Test
    void asignarSinAgenteDevuelve400() throws Exception {
        String numero = crearReporte();
        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("", "agente1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El agente es obligatorio"));
    }

    @Test
    void reporteQueNoExisteDevuelve404() throws Exception {
        mockMvc.perform(put("/api/tiquetes/99999/asignacion")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("agente1", "agente1")))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/tiquetes/99999/historial"))
                .andExpect(status().isNotFound());
    }
}
