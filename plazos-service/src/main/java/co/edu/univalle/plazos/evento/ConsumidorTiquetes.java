package co.edu.univalle.plazos.evento;

import co.edu.univalle.plazos.dto.RegistrarEntradaRequest;
import co.edu.univalle.plazos.service.TableroService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * SCRUM-38 (RF-06): consumidor del evento TiqueteCambioDeEstado.
 * Mantiene actualizado el tablero de vencimientos en tiempo real sin intervención manual.
 */
@Component
public class ConsumidorTiquetes {

    private static final Logger log = LoggerFactory.getLogger(ConsumidorTiquetes.class);

    private final TableroService tableroService;

    public ConsumidorTiquetes(TableroService tableroService) {
        this.tableroService = tableroService;
    }

    @RabbitListener(queues = "${eventos.cola-plazos:plazos.tiquetes.cambio-estado}")
    public void alCambiarEstado(TiqueteCambioDeEstado evento) {
        if (evento == null || evento.tiqueteId() == null || evento.estadoNuevo() == null) {
            log.warn("Evento TiqueteCambioDeEstado inválido ignorado: {}", evento);
            return;
        }

        String estadoNuevo = evento.estadoNuevo().trim().toUpperCase();

        if (evento.vencimiento() == null) {
            if ("RESUELTO".equals(estadoNuevo) || "CERRADO".equals(estadoNuevo)) {
                tableroService.actualizarEstadoSiExiste(evento.tiqueteId(), estadoNuevo);
            } else {
                log.debug("Evento para tiquete {} sin vencimiento aún (estado {}); se omite en tablero",
                        evento.tiqueteId(), estadoNuevo);
            }
            return;
        }

        tableroService.registrar(
                evento.tiqueteId(),
                new RegistrarEntradaRequest(evento.vencimiento(), estadoNuevo));
    }
}
