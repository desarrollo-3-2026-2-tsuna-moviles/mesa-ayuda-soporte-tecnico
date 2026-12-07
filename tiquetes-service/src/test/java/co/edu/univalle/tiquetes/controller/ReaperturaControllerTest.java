package co.edu.univalle.tiquetes.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-50 (RF-10): reabrir un reporte cerrado dentro de 3 días con un motivo.
 * Vuelve a ASIGNADO y queda como movimiento del historial.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:tiquetes-reapertura;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ReaperturaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TiqueteRepository tiqueteRepository;

    private String crearReporte() throws Exception {
        String respuesta = mockMvc.perform(post("/api/tiquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Sin correo","descripcion":"No llegan los correos",
                                 "categoria":"SOFTWARE","prioridad":"MEDIA"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return respuesta.split("\"numero\":")[1].split(",")[0];
    }

    private void cambiarEstado(String numero, String estado) throws Exception {
        mockMvc.perform(put("/api/tiquetes/" + numero + "/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"" + estado + "\"}"))
                .andExpect(status().isOk());
    }

    /** Lleva un reporte nuevo hasta CERRADO pasando por todo el flujo. */
    private String crearReporteCerrado() throws Exception {
        String numero = crearReporte();
        mockMvc.perform(put("/api/tiquetes/" + numero + "/asignacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"agente\":\"agente1\",\"realizadoPor\":\"agente1\"}"))
                .andExpect(status().isOk());
        cambiarEstado(numero, "EN_PROGRESO");
        cambiarEstado(numero, "RESUELTO");
        cambiarEstado(numero, "CERRADO");
        return numero;
    }

    private String motivo(String texto) {
        return "{\"motivo\":\"" + texto + "\"}";
    }

    @Test
    void alCerrarSeGuardaLaFechaDeCierre() throws Exception {
        String numero = crearReporteCerrado();

        Tiquete tiquete = tiqueteRepository.findById(Long.parseLong(numero)).orElseThrow();
        assertNotNull(tiquete.getFechaCierre());
    }

    @Test
    void reabrirDentroDeTresDiasVuelveAAsignadoYQuedaEnElHistorial() throws Exception {
        String numero = crearReporteCerrado();

        mockMvc.perform(put("/api/tiquetes/" + numero + "/reapertura")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(motivo("El correo volvió a fallar")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADO"))
                .andExpect(jsonPath("$.responsable").value("agente1"));

        // Historial: 1) asignación  2) reapertura con motivo
        mockMvc.perform(get("/api/tiquetes/" + numero + "/historial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].estadoAnterior").value("CERRADO"))
                .andExpect(jsonPath("$[1].responsableNuevo").value("agente1"))
                .andExpect(jsonPath("$[1].motivo").value("El correo volvió a fallar"));

        Tiquete tiquete = tiqueteRepository.findById(Long.parseLong(numero)).orElseThrow();
        assertNull(tiquete.getFechaCierre());
    }

    @Test
    void despuesDeTresDiasNoSePuedeReabrir() throws Exception {
        String numero = crearReporteCerrado();
        // Se simula que el cierre fue hace 4 días
        Tiquete tiquete = tiqueteRepository.findById(Long.parseLong(numero)).orElseThrow();
        tiquete.setFechaCierre(LocalDateTime.now().minusDays(4));
        tiqueteRepository.save(tiquete);

        mockMvc.perform(put("/api/tiquetes/" + numero + "/reapertura")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(motivo("Sigue fallando")))
                .andExpect(status().isConflict());
    }

    @Test
    void justoAntesDeLosTresDiasSiSePuedeReabrir() throws Exception {
        String numero = crearReporteCerrado();
        Tiquete tiquete = tiqueteRepository.findById(Long.parseLong(numero)).orElseThrow();
        tiquete.setFechaCierre(LocalDateTime.now().minusDays(3).plusMinutes(5));
        tiqueteRepository.save(tiquete);

        mockMvc.perform(put("/api/tiquetes/" + numero + "/reapertura")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(motivo("Falla de nuevo")))
                .andExpect(status().isOk());
    }

    @Test
    void unReporteQueNoEstaCerradoNoSeReabre() throws Exception {
        String numero = crearReporte();

        mockMvc.perform(put("/api/tiquetes/" + numero + "/reapertura")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(motivo("Quiero reabrir")))
                .andExpect(status().isConflict());
    }

    @Test
    void sinMotivoDevuelve400() throws Exception {
        String numero = crearReporteCerrado();

        mockMvc.perform(put("/api/tiquetes/" + numero + "/reapertura")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(motivo("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El motivo es obligatorio"));
    }
}
