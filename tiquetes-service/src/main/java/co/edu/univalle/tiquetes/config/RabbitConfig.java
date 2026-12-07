package co.edu.univalle.tiquetes.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configuración de RabbitMQ para publicar eventos de tiquetes (RF-06). */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE_TIQUETES = "tiquetes.eventos";
    public static final String ROUTING_KEY_CAMBIO_ESTADO = "tiquete.cambio-estado";

    @Bean
    public TopicExchange tiquetesEventosExchange() {
        return new TopicExchange(EXCHANGE_TIQUETES, true, false);
    }

    @Bean
    public MessageConverter jacksonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
