package co.edu.univalle.tiquetes.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Cliente HTTP hacia plazos-service.
 * Los timeouts se leen de application.yml (exigido por RQ-01): sin ellos,
 * una llamada a un servicio caído tarda lo que el sistema operativo quiera.
 */
@Configuration
public class PlazosClientConfig {

    @Bean
    public RestClient plazosRestClient(
            @Value("${plazos.url}") String url,
            @Value("${plazos.timeout-conexion}") Duration timeoutConexion,
            @Value("${plazos.timeout-lectura}") Duration timeoutLectura) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutConexion);
        factory.setReadTimeout(timeoutLectura);

        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }
}
