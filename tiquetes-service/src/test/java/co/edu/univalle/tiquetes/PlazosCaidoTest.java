package co.edu.univalle.tiquetes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Línea base de RQ-01: con plazos-service caído, tiquetes-service
 * responde rápido con 503 en lugar de quedarse colgado.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PlazosCaidoTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void respondeServicioNoDisponibleEnMenosDeDosSegundos() throws Exception {
        long inicio = System.currentTimeMillis();

        mockMvc.perform(get("/api/diagnostico/plazos")
                        .param("categoria", "RED")
                        .param("prioridad", "ALTA"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.estado").value(503));

        long duracion = System.currentTimeMillis() - inicio;
        assertTrue(duracion < 2000, "Tardó " + duracion + " ms, el límite es 2000 ms");
    }
}
