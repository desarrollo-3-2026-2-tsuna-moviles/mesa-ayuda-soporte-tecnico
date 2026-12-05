package co.edu.univalle.tiquetes.evento;

import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Tiquete;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Publicador de eventos de dominio hacia RabbitMQ (RF-06).
 * Si RabbitMQ no está disponible, registra una advertencia sin interrumpir la operación.
 */
@Component
public class PublicadorEventos {

    private static final Logger log = LoggerFactory.getLogger(PublicadorEventos.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public PublicadorEventos(
            RabbitTemplate rabbitTemplate,
            @Value("${eventos.exchange:tiquetes.eventos}") String exchange,
            @Value("${eventos.routing-key-cambio-estado:tiquete.cambio-estado}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publicarCambioDeEstado(Tiquete tiquete, EstadoTiquete estadoAnterior) {
        publicarCambioDeEstado(TiqueteCambioDeEstado.desde(tiquete, estadoAnterior, LocalDateTime.now()));
    }

    public void publicarCambioDeEstado(TiqueteCambioDeEstado evento) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, evento);
        } catch (AmqpException ex) {
            log.warn("No se pudo publicar TiqueteCambioDeEstado para tiquete {}: {}",
                    evento.tiqueteId(), ex.getMessage());
        }
    }
}
