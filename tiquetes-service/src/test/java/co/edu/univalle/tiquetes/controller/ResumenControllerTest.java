package co.edu.univalle.tiquetes.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoPlazo;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.repository.CapturaRepository;
import co.edu.univalle.tiquetes.repository.ComentarioRepository;
import co.edu.univalle.tiquetes.repository.HistorialAsignacionRepository;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ResumenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TiqueteRepository repositorio;

    @Autowired
    private ComentarioRepository comentarioRepository;

    @Autowired
    private CapturaRepository capturaRepository;

    @Autowired
    private HistorialAsignacionRepository historialRepository;

    @BeforeEach
    void limpiar() {
        comentarioRepository.deleteAll();
        capturaRepository.deleteAll();
        historialRepository.deleteAll();
        repositorio.deleteAll();
    }

    @Test
    void resumePorCategoriaYCuentaSoloVencidosActivos() throws Exception {
        LocalDateTime ahora = LocalDateTime.now();

        guardar(Categoria.RED, EstadoTiquete.ABIERTO, ahora.minusHours(2));
        guardar(Categoria.RED, EstadoTiquete.RESUELTO, ahora.minusHours(3));
        guardar(Categoria.HARDWARE, EstadoTiquete.ASIGNADO, ahora.plusHours(4));

        mockMvc.perform(get("/api/tiquetes/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(Categoria.values().length)))
                .andExpect(jsonPath("$[?(@.categoria=='RED')].abierto").value(1))
                .andExpect(jsonPath("$[?(@.categoria=='RED')].resuelto").value(1))
                .andExpect(jsonPath("$[?(@.categoria=='RED')].vencidos").value(1))
                .andExpect(jsonPath("$[?(@.categoria=='RED')].total").value(2))
                .andExpect(jsonPath("$[?(@.categoria=='HARDWARE')].asignado").value(1))
                .andExpect(jsonPath("$[?(@.categoria=='HARDWARE')].vencidos").value(0));
    }

    private void guardar(Categoria cat, EstadoTiquete estado, LocalDateTime vencimiento) {
        Tiquete t = new Tiquete();
        t.setTitulo("Prueba " + cat);
        t.setDescripcion("Detalle");
        t.setCategoria(cat);
        t.setPrioridad(Prioridad.MEDIA);
        t.setEstado(estado);
        t.setEstadoPlazo(EstadoPlazo.CALCULADO);
        t.setFechaCreacion(LocalDateTime.now().minusDays(1));
        t.setVencimiento(vencimiento);
        repositorio.save(t);
    }
}
