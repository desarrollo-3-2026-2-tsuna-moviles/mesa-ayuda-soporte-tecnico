package co.edu.univalle.tiquetes.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Criterio de RF-08: los comentarios aparecen con autor y hora y no se editan ni eliminan. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:tiquetes-rf08;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ComentarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long crearTiqueteDePrueba() throws Exception {
        String cuerpo = """
                {"titulo":"Falla de red","descripcion":"Sin acceso en sala 3",
                 "categoria":"RED","prioridad":"ALTA"}
                """;
        String respuesta = mockMvc.perform(post("/api/tiquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(respuesta);
        return json.get("numero").asLong();
    }

    @Test
    void agregarYConsultarComentariosEnOrdenCronologico() throws Exception {
        long numero = crearTiqueteDePrueba();

        String primero = """
                {"autor":"solicitante1","contenido":"Adjunto detalle adicional"}
                """;
        String segundo = """
                {"autor":"agente1","contenido":"Revisando el switch del piso 2"}
                """;

        mockMvc.perform(post("/api/tiquetes/{numero}/comentarios", numero)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(primero))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.tiqueteNumero").value(numero))
                .andExpect(jsonPath("$.autor").value("solicitante1"))
                .andExpect(jsonPath("$.contenido").value("Adjunto detalle adicional"))
                .andExpect(jsonPath("$.fechaCreacion").exists());

        mockMvc.perform(post("/api/tiquetes/{numero}/comentarios", numero)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(segundo))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tiquetes/{numero}/comentarios", numero))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].autor").value("solicitante1"))
                .andExpect(jsonPath("$[0].contenido").value("Adjunto detalle adicional"))
                .andExpect(jsonPath("$[0].fechaCreacion").exists())
                .andExpect(jsonPath("$[1].autor").value("agente1"))
                .andExpect(jsonPath("$[1].contenido").value("Revisando el switch del piso 2"))
                .andExpect(jsonPath("$[1].fechaCreacion").exists());
    }

    @Test
    void comentarioConAutorOContenidoVacioDevuelve400() throws Exception {
        long numero = crearTiqueteDePrueba();

        mockMvc.perform(post("/api/tiquetes/{numero}/comentarios", numero)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"\",\"contenido\":\"Texto válido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El autor es obligatorio"));

        mockMvc.perform(post("/api/tiquetes/{numero}/comentarios", numero)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"solicitante1\",\"contenido\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El contenido es obligatorio"));
    }

    @Test
    void tiqueteInexistenteDevuelve404() throws Exception {
        mockMvc.perform(post("/api/tiquetes/99999/comentarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"solicitante1\",\"contenido\":\"Hola\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/tiquetes/99999/comentarios"))
                .andExpect(status().isNotFound());
    }

    @Test
    void noExistenOperacionesParaModificarOEliminarComentarios() throws Exception {
        long numero = crearTiqueteDePrueba();

        String creado = mockMvc.perform(post("/api/tiquetes/{numero}/comentarios", numero)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"solicitante1\",\"contenido\":\"Registro inicial\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long comentarioId = objectMapper.readTree(creado).get("id").asLong();

        mockMvc.perform(put("/api/tiquetes/{numero}/comentarios", numero)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"solicitante1\",\"contenido\":\"Editado\"}"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(patch("/api/tiquetes/{numero}/comentarios", numero)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"Editado\"}"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(delete("/api/tiquetes/{numero}/comentarios", numero))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(put("/api/tiquetes/{numero}/comentarios/{id}", numero, comentarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"solicitante1\",\"contenido\":\"Editado\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/tiquetes/{numero}/comentarios/{id}", numero, comentarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"Editado\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/tiquetes/{numero}/comentarios/{id}", numero, comentarioId))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/tiquetes/{numero}/comentarios", numero))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].contenido").value("Registro inicial"));
    }
}
