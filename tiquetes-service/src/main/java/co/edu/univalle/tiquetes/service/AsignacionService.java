package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.HistorialAsignacion;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.AsignarTiqueteRequest;
import co.edu.univalle.tiquetes.dto.HistorialAsignacionResponse;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.evento.PublicadorEventos;
import co.edu.univalle.tiquetes.exception.AsignacionInvalidaException;
import co.edu.univalle.tiquetes.exception.RecursoNoEncontradoException;
import co.edu.univalle.tiquetes.repository.HistorialAsignacionRepository;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** RF-05: asignar y reasignar reportes dejando cada movimiento en el historial. */
@Service
public class AsignacionService {

    private final TiqueteRepository tiqueteRepository;
    private final HistorialAsignacionRepository historialRepository;
    private final PublicadorEventos publicadorEventos;

    public AsignacionService(TiqueteRepository tiqueteRepository,
            HistorialAsignacionRepository historialRepository,
            PublicadorEventos publicadorEventos) {
        this.tiqueteRepository = tiqueteRepository;
        this.historialRepository = historialRepository;
        this.publicadorEventos = publicadorEventos;
    }

    /**
     * Un agente toma un reporte sin responsable o lo pasa a otro agente.
     * Si el reporte estaba ABIERTO pasa a ASIGNADO.
     */
    @Transactional
    public TiqueteResponse asignar(Long numero, AsignarTiqueteRequest datos) {
        Tiquete tiquete = buscarTiquete(numero);
        String agente = datos.agente().trim();
        String realizadoPor = datos.realizadoPor().trim();

        if (tiquete.getEstado() == EstadoTiquete.RESUELTO || tiquete.getEstado() == EstadoTiquete.CERRADO) {
            throw new AsignacionInvalidaException(
                    "No se puede asignar el reporte " + numero + " porque está " + tiquete.getEstado());
        }
        if (agente.equals(tiquete.getResponsable())) {
            throw new AsignacionInvalidaException("El reporte " + numero + " ya está asignado a " + agente);
        }

        HistorialAsignacion entrada = new HistorialAsignacion(
                tiquete,
                realizadoPor,
                tiquete.getResponsable(),
                agente,
                tiquete.getEstado(),
                LocalDateTime.now());
        historialRepository.save(entrada);

        EstadoTiquete estadoAnterior = tiquete.getEstado();
        tiquete.setResponsable(agente);
        if (tiquete.getEstado() == EstadoTiquete.ABIERTO) {
            tiquete.setEstado(EstadoTiquete.ASIGNADO);
        }
        Tiquete guardado = tiqueteRepository.save(tiquete);
        if (estadoAnterior != guardado.getEstado()) {
            publicadorEventos.publicarCambioDeEstado(guardado, estadoAnterior);
        }
        return TiqueteResponse.desde(guardado);
    }

    /** Historial de asignaciones de un reporte, del más antiguo al más reciente. */
    @Transactional(readOnly = true)
    public List<HistorialAsignacionResponse> historial(Long numero) {
        buscarTiquete(numero);
        List<HistorialAsignacionResponse> respuesta = new ArrayList<>();
        for (HistorialAsignacion h : historialRepository.findByTiqueteIdOrderByIdAsc(numero)) {
            respuesta.add(HistorialAsignacionResponse.desde(h));
        }
        return respuesta;
    }

    private Tiquete buscarTiquete(Long numero) {
        return tiqueteRepository.findById(numero)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el reporte " + numero));
    }
}
