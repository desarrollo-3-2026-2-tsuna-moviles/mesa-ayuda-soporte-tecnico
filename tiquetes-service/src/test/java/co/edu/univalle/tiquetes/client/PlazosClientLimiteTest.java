package co.edu.univalle.tiquetes.client;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.univalle.tiquetes.exception.PlazosNoDisponibleException;
import java.net.ServerSocket;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * SCRUM-46 (RQ-01): aunque plazos-service se quede "colgado" más tiempo que
 * los timeouts del RestClient, el límite total corta la llamada a tiempo.
 * Prueba unitaria: sin Spring, sin Docker.
 */
class PlazosClientLimiteTest {

    @Test
    void unPlazosColgadoSeCortaAlLimiteTotal() throws Exception {
        // Servidor que acepta la conexión pero nunca responde
        try (ServerSocket servidorMudo = new ServerSocket(0)) {
            SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
            fabrica.setConnectTimeout(Duration.ofSeconds(5));
            fabrica.setReadTimeout(Duration.ofSeconds(5));
            RestClient restClient = RestClient.builder()
                    .baseUrl("http://localhost:" + servidorMudo.getLocalPort())
                    .requestFactory(fabrica)
                    .build();

            PlazosClient cliente = new PlazosClient(restClient, Duration.ofMillis(500));

            long inicio = System.currentTimeMillis();
            assertThrows(PlazosNoDisponibleException.class,
                    () -> cliente.obtenerCompromiso("RED", "ALTA"));
            long duracion = System.currentTimeMillis() - inicio;

            // Sin el límite total tardaría 5 s (el readTimeout)
            assertTrue(duracion < 2000, "Tardó " + duracion + " ms");
        }
    }

    @Test
    void plazosCaidoSigueLanzandoLaExcepcion() {
        RestClient restClient = RestClient.builder().baseUrl("http://localhost:1").build();
        PlazosClient cliente = new PlazosClient(restClient, Duration.ofMillis(1500));

        assertThrows(PlazosNoDisponibleException.class,
                () -> cliente.obtenerCompromiso("RED", "ALTA"));
    }
}
