package co.edu.univalle.plazos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CompromisoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void devuelveElCompromisoDeUnaCombinacionExistente() throws Exception {
        // RED + MEDIA = 8 horas según DatosIniciales
        mockMvc.perform(get("/api/compromisos")
                        .param("categoria", "RED")
                        .param("prioridad", "MEDIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horasRespuesta").value(8));
    }

    @Test
    void rechazaUnaCategoriaQueNoExiste() throws Exception {
        mockMvc.perform(get("/api/compromisos")
                        .param("categoria", "IMPRESORAS")
                        .param("prioridad", "ALTA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }
}
