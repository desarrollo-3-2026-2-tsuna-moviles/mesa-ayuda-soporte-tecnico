package co.edu.univalle.tiquetes.client;

import co.edu.univalle.tiquetes.exception.PlazosNoDisponibleException;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PlazosClient {

    private final RestClient restClient;

    /**
     * SCRUM-46 (RQ-01): límite total de la llamada.
     * Los timeouts de conexión y lectura NO cubren la búsqueda del nombre
     * "plazos-service": con el contenedor detenido esa búsqueda tardaba ~8 s.
     * Este límite corta la llamada completa, incluida la búsqueda del nombre.
     */
    private final long limiteTotalMs;

    /** Hilos para hacer la llamada y poder cortarla cuando pasa el límite. */
    private final ExecutorService hilos = Executors.newFixedThreadPool(8);

    public PlazosClient(RestClient plazosRestClient,
            @Value("${plazos.timeout-total:1500ms}") Duration limiteTotal) {
        this.restClient = plazosRestClient;
        this.limiteTotalMs = limiteTotal.toMillis();
    }

    /**
     * Pide a plazos-service las horas de respuesta para una categoría y prioridad.
     * Si no responde dentro del límite total, lanza PlazosNoDisponibleException.
     */
    public CompromisoDto obtenerCompromiso(String categoria, String prioridad) {
        CompletableFuture<CompromisoDto> llamada =
                CompletableFuture.supplyAsync(() -> pedir(categoria, prioridad), hilos);
        try {
            return llamada.get(limiteTotalMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException ex) {
            llamada.cancel(true);
            throw new PlazosNoDisponibleException(
                    "plazos-service no respondió en " + limiteTotalMs + " ms");
        } catch (ExecutionException ex) {
            if (ex.getCause() instanceof PlazosNoDisponibleException) {
                throw (PlazosNoDisponibleException) ex.getCause();
            }
            throw new PlazosNoDisponibleException("plazos-service no respondió: " + ex.getCause().getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new PlazosNoDisponibleException("Se interrumpió la llamada a plazos-service");
        }
    }

    /** La llamada HTTP en sí, con los timeouts de conexión y lectura del RestClient. */
    private CompromisoDto pedir(String categoria, String prioridad) {
        try {
            return restClient.get()
                    .uri(uri -> uri.path("/api/compromisos")
                            .queryParam("categoria", categoria)
                            .queryParam("prioridad", prioridad)
                            .build())
                    .retrieve()
                    .body(CompromisoDto.class);
        } catch (RestClientException ex) {
            throw new PlazosNoDisponibleException("plazos-service no respondió: " + ex.getMessage());
        }
    }
}
