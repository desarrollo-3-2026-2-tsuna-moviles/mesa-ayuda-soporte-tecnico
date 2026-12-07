package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.evento.PublicadorEventos;
import co.edu.univalle.tiquetes.exception.AccesoDenegadoException;
import co.edu.univalle.tiquetes.exception.CambioDeEstadoInvalidoException;
import co.edu.univalle.tiquetes.exception.RecursoNoEncontradoException;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SCRUM-34: cambio de estado de un reporte según la matriz de autorización.
 *
 * Agente (cambios permitidos):
 *   ASIGNADO -> EN_PROGRESO -> RESUELTO -> CERRADO
 *   RESUELTO -> EN_PROGRESO   (si la solución no sirvió)
 *   Para pasar de ABIERTO a ASIGNADO se usa PUT /asignacion (RF-05).
 *
 * Solicitante:
 *   Solo puede cerrar su propio reporte y solo si está RESUELTO.
 */
@Service
public class CambioEstadoService {

    private final TiqueteRepository repositorio;
    private final PublicadorEventos publicadorEventos;

    public CambioEstadoService(TiqueteRepository repositorio, PublicadorEventos publicadorEventos) {
        this.repositorio = repositorio;
        this.publicadorEventos = publicadorEventos;
    }

    /**
     * @param soloDe nombre del solicitante si quien pide el cambio es solicitante;
     *               null si es agente.
     */
    @Transactional
    public TiqueteResponse cambiarEstado(Long numero, EstadoTiquete nuevo, String soloDe) {
        Tiquete tiquete = repositorio.findById(numero)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el reporte " + numero));
        EstadoTiquete actual = tiquete.getEstado();

        if (soloDe != null) {
            validarCambioDelSolicitante(tiquete, nuevo, soloDe);
        } else if (!esCambioPermitidoAlAgente(actual, nuevo)) {
            throw new CambioDeEstadoInvalidoException(
                    "El reporte " + numero + " no puede pasar de " + actual + " a " + nuevo);
        }

        tiquete.setEstado(nuevo);
        // SCRUM-50: se guarda cuándo se cerró para el plazo de 3 días de la reapertura
        if (nuevo == EstadoTiquete.CERRADO) {
            tiquete.setFechaCierre(LocalDateTime.now());
        }
        Tiquete guardado = repositorio.save(tiquete);
        // RF-06: todo cambio de estado se publica como evento
        publicadorEventos.publicarCambioDeEstado(guardado, actual);
        return TiqueteResponse.desde(guardado);
    }

    private void validarCambioDelSolicitante(Tiquete tiquete, EstadoTiquete nuevo, String solicitante) {
        if (!solicitante.equals(tiquete.getSolicitante())) {
            throw new AccesoDenegadoException("El reporte " + tiquete.getId() + " no es tuyo");
        }
        if (nuevo != EstadoTiquete.CERRADO) {
            throw new AccesoDenegadoException("El solicitante solo puede cerrar sus reportes");
        }
        if (tiquete.getEstado() != EstadoTiquete.RESUELTO) {
            throw new CambioDeEstadoInvalidoException(
                    "Solo se puede cerrar un reporte RESUELTO; este está " + tiquete.getEstado());
        }
    }

    private boolean esCambioPermitidoAlAgente(EstadoTiquete actual, EstadoTiquete nuevo) {
        if (actual == EstadoTiquete.ASIGNADO && nuevo == EstadoTiquete.EN_PROGRESO) {
            return true;
        }
        if (actual == EstadoTiquete.EN_PROGRESO && nuevo == EstadoTiquete.RESUELTO) {
            return true;
        }
        if (actual == EstadoTiquete.RESUELTO && nuevo == EstadoTiquete.EN_PROGRESO) {
            return true;
        }
        if (actual == EstadoTiquete.RESUELTO && nuevo == EstadoTiquete.CERRADO) {
            return true;
        }
        return false;
    }
}
