package co.edu.univalle.tiquetes.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.univalle.tiquetes.almacen.AlmacenEnMemoria;
import co.edu.univalle.tiquetes.domain.Captura;
import co.edu.univalle.tiquetes.repository.CapturaRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

/**
 * SCRUM-36 (RF-02): criterio de Jira: se adjunta una imagen, se consulta el
 * reporte y se descarga; la tabla guarda una clave, no binarios.
 * MinIO se reemplaza por un almacén en memoria.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:tiquetes-capturas;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class CapturaControllerTest {

    @TestConfiguration
    static class ConfiguracionDePrueba {
        @Bean
        @Primary
        AlmacenEnMemoria almacenEnMemoria() {
            return new AlmacenEnMemoria();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlmacenEnMemoria almacen;

    @Autowired
    private CapturaRepository capturaRepository;

    private static final byte[] IMAGEN = {(byte) 0x89, 'P', 'N', 'G', 1, 2, 3, 4};

    private String crearReporte() throws Exception {
        String respuesta = mockMvc.perform(post("/api/tiquetes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Pantalla azul","descripcion":"El PC muestra pantalla azul",
                                 "categoria":"SOFTWARE","prioridad":"ALTA"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return respuesta.split("\"numero\":")[1].split(",")[0];
    }

    private MockMultipartFile imagen(String nombre) {
        return new MockMultipartFile("archivo", nombre, "image/png", IMAGEN);
    }

    @Test
    void adjuntarConsultarYDescargarUnaCaptura() throws Exception {
        String numero = crearReporte();

        String respuesta = mockMvc.perform(multipart("/api/tiquetes/" + numero + "/capturas").file(imagen("error.png")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreArchivo").value("error.png"))
                .andExpect(jsonPath("$.tipoContenido").value("image/png"))
                .andExpect(jsonPath("$.tamano").value(IMAGEN.length))
                .andReturn().getResponse().getContentAsString();
        String id = respuesta.split("\"id\":")[1].split(",")[0];

        mockMvc.perform(get("/api/tiquetes/" + numero + "/capturas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].urlDescarga").value("/api/tiquetes/" + numero + "/capturas/" + id));

        mockMvc.perform(get("/api/tiquetes/" + numero + "/capturas/" + id))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"))
                .andExpect(content().bytes(IMAGEN));
    }

    @Test
    void laTablaGuardaSoloLaClaveYElArchivoQuedaEnElAlmacen() throws Exception {
        String numero = crearReporte();
        mockMvc.perform(multipart("/api/tiquetes/" + numero + "/capturas").file(imagen("a.png")))
                .andExpect(status().isCreated());

        List<Captura> guardadas = capturaRepository.findByTiqueteIdOrderByIdAsc(Long.parseLong(numero));
        String clave = guardadas.get(0).getClave();
        assertTrue(clave.startsWith("tiquete-" + numero + "/"));
        assertTrue(almacen.existe(clave));
    }

    @Test
    void noSePermitenMasDeTresCapturas() throws Exception {
        String numero = crearReporte();
        for (int i = 1; i <= 3; i++) {
            mockMvc.perform(multipart("/api/tiquetes/" + numero + "/capturas").file(imagen("c" + i + ".png")))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(multipart("/api/tiquetes/" + numero + "/capturas").file(imagen("c4.png")))
                .andExpect(status().isConflict());
    }

    @Test
    void unArchivoQueNoEsImagenDevuelve400() throws Exception {
        String numero = crearReporte();
        MockMultipartFile texto = new MockMultipartFile("archivo", "notas.txt", "text/plain", "hola".getBytes());

        mockMvc.perform(multipart("/api/tiquetes/" + numero + "/capturas").file(texto))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sinArchivoDevuelve400() throws Exception {
        String numero = crearReporte();

        mockMvc.perform(multipart("/api/tiquetes/" + numero + "/capturas"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reporteOCapturaQueNoExistenDevuelven404() throws Exception {
        mockMvc.perform(multipart("/api/tiquetes/99999/capturas").file(imagen("x.png")))
                .andExpect(status().isNotFound());

        String numero = crearReporte();
        mockMvc.perform(get("/api/tiquetes/" + numero + "/capturas/99999"))
                .andExpect(status().isNotFound());
    }
}
