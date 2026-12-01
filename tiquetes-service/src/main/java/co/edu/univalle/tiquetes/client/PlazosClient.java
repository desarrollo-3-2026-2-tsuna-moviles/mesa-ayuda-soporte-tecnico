package co.edu.univalle.tiquetes.client;

import co.edu.univalle.tiquetes.exception.PlazosNoDisponibleException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PlazosClient {

    private final RestClient restClient;

    public PlazosClient(RestClient plazosRestClient) {
        this.restClient = plazosRestClient;
    }

    /**
     * Pide a plazos-service las horas de respuesta para una categoría y prioridad.
     * Si no responde dentro del timeout, lanza PlazosNoDisponibleException.
     */
    public CompromisoDto obtenerCompromiso(String categoria, String prioridad) {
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
