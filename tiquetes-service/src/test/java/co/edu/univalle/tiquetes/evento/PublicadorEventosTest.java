package co.edu.univalle.tiquetes.evento;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import co.edu.univalle.tiquetes.config.RabbitConfig;
import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

/** Pruebas unitarias de RF-06: contrato del evento TiqueteCambioDeEstado y publicación en RabbitMQ. */
class PublicadorEventosTest {

    @Test
    void publicarEnviaAlExchangeYRoutingKeyDelContrato() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        PublicadorEventos publicador = new PublicadorEventos(
                rabbitTemplate, RabbitConfig.EXCHANGE_TIQUETES, RabbitConfig.ROUTING_KEY_CAMBIO_ESTADO);

        TiqueteCambioDeEstado evento = new TiqueteCambioDeEstado(
                15L,
                "EN_PROGRESO",
                "RESUELTO",
                "HARDWARE",
                "ALTA",
                LocalDateTime.of(2026, 10, 20, 14, 0),
                LocalDateTime.of(2026, 10, 19, 16, 30));

        publicador.publicarCambioDeEstado(evento);

        verify(rabbitTemplate).convertAndSend("tiquetes.eventos", "tiquete.cambio-estado", evento);
    }

    @Test
    void desdeMapeaTodosLosCamposIncluyendoVencimientoNulo() {
        Tiquete tiquete = new Tiquete();
        tiquete.setCategoria(Categoria.RED);
        tiquete.setPrioridad(Prioridad.CRITICA);
        tiquete.setEstado(EstadoTiquete.ASIGNADO);

        LocalDateTime fechaCambio = LocalDateTime.of(2026, 12, 5, 10, 15);
        TiqueteCambioDeEstado sinVencimiento = TiqueteCambioDeEstado.desde(
                tiquete, EstadoTiquete.ABIERTO, fechaCambio);

        assertNull(sinVencimiento.tiqueteId());
        assertEquals("ABIERTO", sinVencimiento.estadoAnterior());
        assertEquals("ASIGNADO", sinVencimiento.estadoNuevo());
        assertEquals("RED", sinVencimiento.categoria());
        assertEquals("CRITICA", sinVencimiento.prioridad());
        assertNull(sinVencimiento.vencimiento());
        assertEquals(fechaCambio, sinVencimiento.fechaCambio());

        LocalDateTime vencimiento = LocalDateTime.of(2026, 12, 6, 10, 15);
        tiquete.setVencimiento(vencimiento);
        TiqueteCambioDeEstado conVencimiento = TiqueteCambioDeEstado.desde(
                tiquete, EstadoTiquete.ABIERTO, fechaCambio);

        assertEquals(vencimiento, conVencimiento.vencimiento());
    }

    @Test
    void siRabbitEstaCaidoNoLanzaExcepcion() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        TiqueteCambioDeEstado evento = new TiqueteCambioDeEstado(
                1L, "ABIERTO", "ASIGNADO", "SOFTWARE", "MEDIA", null, LocalDateTime.now());
        doThrow(new AmqpConnectException(new RuntimeException("RabbitMQ caído")))
                .when(rabbitTemplate).convertAndSend("tiquetes.eventos", "tiquete.cambio-estado", evento);

        PublicadorEventos publicador = new PublicadorEventos(
                rabbitTemplate, RabbitConfig.EXCHANGE_TIQUETES, RabbitConfig.ROUTING_KEY_CAMBIO_ESTADO);

        assertDoesNotThrow(() -> publicador.publicarCambioDeEstado(evento));
    }

    @Test
    void serializaJsonConCamposYFechasIsoSegunContrato() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);

        TiqueteCambioDeEstado evento = new TiqueteCambioDeEstado(
                15L,
                "EN_PROGRESO",
                "RESUELTO",
                "HARDWARE",
                "ALTA",
                LocalDateTime.of(2026, 10, 20, 14, 0),
                LocalDateTime.of(2026, 10, 19, 16, 30));

        Message mensaje = converter.toMessage(evento, new MessageProperties());
        JsonNode json = objectMapper.readTree(new String(mensaje.getBody(), StandardCharsets.UTF_8));

        assertEquals(15, json.get("tiqueteId").asLong());
        assertEquals("EN_PROGRESO", json.get("estadoAnterior").asText());
        assertEquals("RESUELTO", json.get("estadoNuevo").asText());
        assertEquals("HARDWARE", json.get("categoria").asText());
        assertEquals("ALTA", json.get("prioridad").asText());
        assertEquals("2026-10-20T14:00:00", json.get("vencimiento").asText());
        assertEquals("2026-10-19T16:30:00", json.get("fechaCambio").asText());
    }
}
