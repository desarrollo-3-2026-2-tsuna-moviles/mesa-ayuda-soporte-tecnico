package co.edu.univalle.plazos.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-32: pruebas de integración de /api/tablero (RF-07) con MockMvc y H2.
 * Cada prueba usa números de reporte distintos para no chocar entre sí.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:plazos-tablero;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TableroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Arma el JSON del PUT con una fecha sin nanosegundos. */
    private String cuerpo(LocalDateTime vencimiento, String estado) {
        return "{\"vencimiento\":\"" + vencimiento.withNano(0) + "\",\"estadoTiquete\":\"" + estado + "\"}";
    }

    private void registrar(long numero, LocalDateTime vencimiento, String estado) throws Exception {
        mockMvc.perform(put("/api/tablero/" + numero)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(vencimiento, estado)))
                .andExpect(status().isNoContent());
    }

    @Test
    void reporteVencidoSaleEnLaListaDeVencidos() throws Exception {
        registrar(101, LocalDateTime.now().minusHours(2), "ABIERTO");

        mockMvc.perform(get("/api/tablero"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horaServidor").exists())
                .andExpect(jsonPath("$.vencidos[?(@.numeroTiquete == 101)]").exists())
                .andExpect(jsonPath("$.venceHoy[?(@.numeroTiquete == 101)]").doesNotExist())
                .andExpect(jsonPath("$.venceEstaSemana[?(@.numeroTiquete == 101)]").doesNotExist());
    }

    @Test
    void reporteQueVenceEnTresDiasSaleEnEstaSemana() throws Exception {
        registrar(102, LocalDateTime.now().plusDays(3), "ASIGNADO");

        mockMvc.perform(get("/api/tablero"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.venceEstaSemana[?(@.numeroTiquete == 102)]").exists())
                .andExpect(jsonPath("$.vencidos[?(@.numeroTiquete == 102)]").doesNotExist());
    }

    @Test
    void reporteResueltoNoSaleEnElTablero() throws Exception {
        registrar(103, LocalDateTime.now().minusHours(1), "RESUELTO");

        mockMvc.perform(get("/api/tablero"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vencidos[?(@.numeroTiquete == 103)]").doesNotExist())
                .andExpect(jsonPath("$.venceHoy[?(@.numeroTiquete == 103)]").doesNotExist())
                .andExpect(jsonPath("$.venceEstaSemana[?(@.numeroTiquete == 103)]").doesNotExist());
    }

    @Test
    void registrarDosVecesElMismoReporteLoActualiza() throws Exception {
        registrar(104, LocalDateTime.now().minusHours(3), "ABIERTO");
        registrar(104, LocalDateTime.now().plusDays(2), "EN_PROGRESO");

        // Queda una sola vez y en la lista nueva
        mockMvc.perform(get("/api/tablero"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vencidos[?(@.numeroTiquete == 104)]").doesNotExist())
                .andExpect(jsonPath("$.venceEstaSemana[?(@.numeroTiquete == 104)]").exists());
    }

    @Test
    void registrarSinVencimientoDevuelve400() throws Exception {
        mockMvc.perform(put("/api/tablero/105")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estadoTiquete\":\"ABIERTO\"}"))
                .andExpect(status().isBadRequest());
    }
}
