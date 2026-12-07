package co.edu.univalle.plazos.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper.TypePrecedence;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SCRUM-38 (RF-06): configuración de RabbitMQ para consumir eventos de tiquetes.
 * Usa TypePrecedence.INFERRED para deserializar el JSON según la firma del @RabbitListener
 * sin acoplarse al nombre de paquete de tiquetes-service.
 */
@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange tiquetesEventosExchange(
            @Value("${eventos.exchange:tiquetes.eventos}") String exchange) {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    public Queue colaPlazosCambioEstado(
            @Value("${eventos.cola-plazos:plazos.tiquetes.cambio-estado}") String cola) {
        return new Queue(cola, true);
    }

    @Bean
    public Binding bindingCambioEstado(
            Queue colaPlazosCambioEstado,
            TopicExchange tiquetesEventosExchange,
            @Value("${eventos.routing-key-cambio-estado:tiquete.cambio-estado}") String routingKey) {
        return BindingBuilder.bind(colaPlazosCambioEstado)
                .to(tiquetesEventosExchange)
                .with(routingKey);
    }

    @Bean
    public MessageConverter jacksonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
