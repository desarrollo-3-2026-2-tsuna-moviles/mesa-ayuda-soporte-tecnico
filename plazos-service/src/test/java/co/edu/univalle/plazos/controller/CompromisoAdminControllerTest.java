package co.edu.univalle.plazos.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Compromiso;
import co.edu.univalle.plazos.domain.Prioridad;
import co.edu.univalle.plazos.repository.CompromisoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CompromisoAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CompromisoRepository repositorio;

    @Test
    void listaTodosYActualizaHorasParaNuevosReportes() throws Exception {
        mockMvc.perform(get("/api/compromisos/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(20)));

        Compromiso redAlta = repositorio.findByCategoriaAndPrioridad(Categoria.RED, Prioridad.ALTA).orElseThrow();
        int horasOriginales = redAlta.getHorasRespuesta();

        try {
            mockMvc.perform(put("/api/compromisos/{id}", redAlta.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"horasRespuesta\":12}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.horasRespuesta").value(12));

            mockMvc.perform(get("/api/compromisos")
                            .param("categoria", "RED")
                            .param("prioridad", "ALTA"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.horasRespuesta").value(12));
        } finally {
            redAlta.setHorasRespuesta(horasOriginales);
            repositorio.save(redAlta);
        }
    }

    @Test
    void rechazaHorasInvalidasOIdInexistente() throws Exception {
        Compromiso cualquiera = repositorio.findAll().get(0);

        mockMvc.perform(put("/api/compromisos/{id}", cualquiera.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"horasRespuesta\":0}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/compromisos/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"horasRespuesta\":6}"))
                .andExpect(status().isNotFound());
    }
}
