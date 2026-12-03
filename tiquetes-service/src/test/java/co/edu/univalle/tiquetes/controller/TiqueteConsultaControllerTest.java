package co.edu.univalle.tiquetes.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

/**
 * SCRUM-32: pruebas de integración de /api/tiquetes (crear, consultar y listar)
 * con MockMvc y H2. En las pruebas plazos-service está caído, así que el
 * reporte se guarda con plazo PENDIENTE (RQ-01).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:tiquetes-consulta;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TiqueteConsultaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String REPORTE = """
            {"titulo":"Impresora atascada","descripcion":"La impresora del piso 2 no saca hojas",
             "categoria":"HARDWARE","prioridad":"BAJA"}
            """;

    /** Crea un reporte y devuelve su número. */
    private String crearReporte() throws Exception {
        String respuesta = mockMvc.perform(post("/api/tiquetes")
                        .contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return respuesta.split("\"numero\":")[1].split(",")[0];
    }

    @Test
    void conPlazosCaidoElReporteQuedaConPlazoPendiente() throws Exception {
        mockMvc.perform(post("/api/tiquetes")
                        .contentType(MediaType.APPLICATION_JSON).content(REPORTE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estadoPlazo").value("PENDIENTE"))
                .andExpect(jsonPath("$.vencimiento").doesNotExist())
                .andExpect(jsonPath("$.responsable").doesNotExist());
    }

    @Test
    void consultarPorNumeroDevuelveElMismoReporte() throws Exception {
        String numero = crearReporte();

        mockMvc.perform(get("/api/tiquetes/" + numero))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value(Integer.parseInt(numero)))
                .andExpect(jsonPath("$.titulo").value("Impresora atascada"))
                .andExpect(jsonPath("$.categoria").value("HARDWARE"))
                .andExpect(jsonPath("$.prioridad").value("BAJA"))
                .andExpect(jsonPath("$.estado").value("ABIERTO"));
    }

    @Test
    void elListadoIncluyeLosReportesCreados() throws Exception {
        String numero = crearReporte();

        mockMvc.perform(get("/api/tiquetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.numero == " + numero + ")]").exists());
    }

    @Test
    void categoriaQueNoExisteDevuelve400() throws Exception {
        String malo = """
                {"titulo":"Algo","descripcion":"Algo pasa","categoria":"IMPRESORAS","prioridad":"BAJA"}
                """;
        mockMvc.perform(post("/api/tiquetes")
                        .contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }

    @Test
    void sinPrioridadDevuelve400ConMensaje() throws Exception {
        String sinPrioridad = """
                {"titulo":"Algo","descripcion":"Algo pasa","categoria":"RED"}
                """;
        mockMvc.perform(post("/api/tiquetes")
                        .contentType(MediaType.APPLICATION_JSON).content(sinPrioridad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La prioridad es obligatoria"));
    }

    @Test
    void metodoNoPermitidoDevuelve405() throws Exception {
        mockMvc.perform(delete("/api/tiquetes"))
                .andExpect(status().isMethodNotAllowed());
    }
}
