package co.edu.univalle.tiquetes.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoPlazo;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.repository.ComentarioRepository;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ComentarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TiqueteRepository tiqueteRepository;

    @Autowired
    private ComentarioRepository comentarioRepository;

    private Long tiqueteId;

    @BeforeEach
    void preparar() {
        comentarioRepository.deleteAll();
        tiqueteRepository.deleteAll();

        Tiquete tiquete = new Tiquete();
        tiquete.setTitulo("No enciende el monitor");
        tiquete.setDescripcion("El monitor del puesto 4 no da imagen");
        tiquete.setCategoria(Categoria.HARDWARE);
        tiquete.setPrioridad(Prioridad.MEDIA);
        tiquete.setEstado(EstadoTiquete.ABIERTO);
        tiquete.setEstadoPlazo(EstadoPlazo.PENDIENTE);
        tiquete.setFechaCreacion(LocalDateTime.now());
        tiqueteId = tiqueteRepository.save(tiquete).getId();
    }

    @Test
    void agregaYConsultaComentariosEnOrdenCronologico() throws Exception {
        mockMvc.perform(post("/api/tiquetes/{numero}/comentarios", tiqueteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "autor": "solicitante1",
                                  "contenido": "Ya revisé el cable de poder y sigue igual."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.tiqueteNumero").value(tiqueteId))
                .andExpect(jsonPath("$.autor").value("solicitante1"))
                .andExpect(jsonPath("$.contenido").value("Ya revisé el cable de poder y sigue igual."))
                .andExpect(jsonPath("$.fechaCreacion").isNotEmpty());

        mockMvc.perform(post("/api/tiquetes/{numero}/comentarios", tiqueteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "autor": "agente1",
                                  "contenido": "En camino con un cable de repuesto."
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tiquetes/{numero}/comentarios", tiqueteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].autor").value("solicitante1"))
                .andExpect(jsonPath("$[1].autor").value("agente1"));
    }

    @Test
    void noExponeOperacionesParaEditarOEliminarComentarios() throws Exception {
        mockMvc.perform(put("/api/tiquetes/{numero}/comentarios", tiqueteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"agente1\",\"contenido\":\"Editado\"}"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(patch("/api/tiquetes/{numero}/comentarios", tiqueteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"Editado\"}"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(delete("/api/tiquetes/{numero}/comentarios", tiqueteId))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(delete("/api/tiquetes/{numero}/comentarios/1", tiqueteId))
                .andExpect(status().isNotFound());
    }

    @Test
    void devuelve404SiElReporteNoExiste() throws Exception {
        mockMvc.perform(get("/api/tiquetes/999999/comentarios"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/tiquetes/999999/comentarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"agente1\",\"contenido\":\"Hola\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechazaDatosInvalidosCon400() throws Exception {
        mockMvc.perform(post("/api/tiquetes/{numero}/comentarios", tiqueteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"\",\"contenido\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
