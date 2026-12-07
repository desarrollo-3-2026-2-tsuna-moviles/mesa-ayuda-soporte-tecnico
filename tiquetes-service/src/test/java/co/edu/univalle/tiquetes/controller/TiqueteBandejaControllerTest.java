package co.edu.univalle.tiquetes.controller;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoPlazo;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-26 (RF-04): pruebas de integración de la bandeja paginada con filtros
 * y ordenada por vencimiento, usando los 150 reportes de la semilla.
 */
@SpringBootTest(properties = {
        "semilla.activa=true",
        "spring.datasource.url=jdbc:h2:mem:tiquetes-bandeja;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TiqueteBandejaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TiqueteRepository repositorio;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void conSemillaDevuelvePaginasDeVeinte() throws Exception {
        mockMvc.perform(get("/api/tiquetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(20))
                .andExpect(jsonPath("$.totalElements").value(150))
                .andExpect(jsonPath("$.totalPages").value(8))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    void ultimaPaginaDevuelveLosDiezRestantes() throws Exception {
        mockMvc.perform(get("/api/tiquetes").param("page", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void ordenaPorVencimientoAscendentePorDefecto() throws Exception {
        String cuerpo = mockMvc.perform(get("/api/tiquetes"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode contenido = objectMapper.readTree(cuerpo).get("content");
        LocalDateTime anterior = null;
        for (JsonNode item : contenido) {
            LocalDateTime actual = LocalDateTime.parse(item.get("vencimiento").asText());
            if (anterior != null) {
                assertFalse(actual.isBefore(anterior),
                        "El vencimiento " + actual + " debería ser >= " + anterior);
            }
            anterior = actual;
        }
    }

    @Test
    void filtraPorEstado() throws Exception {
        mockMvc.perform(get("/api/tiquetes").param("estado", "ABIERTO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(30))
                .andExpect(jsonPath("$.content.length()").value(20))
                .andExpect(jsonPath("$.content[*].estado", everyItem(is("ABIERTO"))));
    }

    @Test
    void filtraPorCategoria() throws Exception {
        mockMvc.perform(get("/api/tiquetes").param("categoria", "HARDWARE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(30))
                .andExpect(jsonPath("$.content[*].categoria", everyItem(is("HARDWARE"))));
    }

    @Test
    void filtraPorPrioridad() throws Exception {
        mockMvc.perform(get("/api/tiquetes").param("prioridad", "CRITICA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(37))
                .andExpect(jsonPath("$.content[*].prioridad", everyItem(is("CRITICA"))));
    }

    @Test
    void filtroCombinadoEstadoYPrioridadDevuelveExactamenteLosQueCumplenAmbas() throws Exception {
        mockMvc.perform(get("/api/tiquetes")
                        .param("estado", "ABIERTO")
                        .param("prioridad", "CRITICA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(7))
                .andExpect(jsonPath("$.content.length()").value(7))
                .andExpect(jsonPath("$.content[*].estado", everyItem(is("ABIERTO"))))
                .andExpect(jsonPath("$.content[*].prioridad", everyItem(is("CRITICA"))));
    }

    @Test
    void filtraPorResponsableSinDistinguirMayusculas() throws Exception {
        Tiquete t = new Tiquete();
        t.setTitulo("Prueba responsable");
        t.setDescripcion("Tiquete temporal para probar filtro por responsable");
        t.setCategoria(Categoria.RED);
        t.setPrioridad(Prioridad.ALTA);
        t.setEstado(EstadoTiquete.ASIGNADO);
        t.setFechaCreacion(LocalDateTime.now());
        t.setVencimiento(LocalDateTime.now().plusHours(8));
        t.setEstadoPlazo(EstadoPlazo.CALCULADO);
        t.setResponsable("agente-bandeja");
        Tiquete guardado = repositorio.save(t);

        try {
            mockMvc.perform(get("/api/tiquetes").param("responsable", "AGENTE-BANDEJA"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.content[0].responsable").value("agente-bandeja"));
        } finally {
            repositorio.deleteById(guardado.getId());
        }
    }

    @Test
    void filtroConEstadoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/tiquetes").param("estado", "INEXISTENTE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }
}
