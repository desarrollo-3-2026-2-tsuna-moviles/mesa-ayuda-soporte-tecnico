package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.HistorialAsignacion;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.evento.PublicadorEventos;
import co.edu.univalle.tiquetes.exception.AccesoDenegadoException;
import co.edu.univalle.tiquetes.exception.RecursoNoEncontradoException;
import co.edu.univalle.tiquetes.exception.ReaperturaInvalidaException;
import co.edu.univalle.tiquetes.repository.HistorialAsignacionRepository;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SCRUM-50 (RF-10, opcional): el solicitante reabre su reporte cerrado
 * dentro de los 3 días siguientes al cierre, dejando un motivo.
 * El reporte vuelve a ASIGNADO con el mismo responsable y queda
 * como un movimiento más en el historial.
 */
@Service
public class ReaperturaService {

    public static final int DIAS_PARA_REABRIR = 3;

    private final TiqueteRepository tiqueteRepository;
    private final HistorialAsignacionRepository historialRepository;
    private final PublicadorEventos publicadorEventos;

    public ReaperturaService(TiqueteRepository tiqueteRepository,
            HistorialAsignacionRepository historialRepository,
            PublicadorEventos publicadorEventos) {
        this.tiqueteRepository = tiqueteRepository;
        this.historialRepository = historialRepository;
        this.publicadorEventos = publicadorEventos;
    }

    /**
     * @param soloDe  nombre del solicitante si la seguridad está activa; null en las pruebas sin seguridad
     * @param usuario quien hace la reapertura (para el historial)
     * @param ahora   fecha actual; llega como parámetro para poder probar el plazo de 3 días
     */
    @Transactional
    public TiqueteResponse reabrir(Long numero, String motivo, String soloDe, String usuario, LocalDateTime ahora) {
        Tiquete tiquete = tiqueteRepository.findById(numero)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el reporte " + numero));

        if (soloDe != null && !soloDe.equals(tiquete.getSolicitante())) {
            throw new AccesoDenegadoException("El reporte " + numero + " no es tuyo");
        }
        if (tiquete.getEstado() != EstadoTiquete.CERRADO) {
            throw new ReaperturaInvalidaException(
                    "Solo se puede reabrir un reporte CERRADO; este está " + tiquete.getEstado());
        }
        if (tiquete.getFechaCierre() == null
                || ahora.isAfter(tiquete.getFechaCierre().plusDays(DIAS_PARA_REABRIR))) {
            throw new ReaperturaInvalidaException(
                    "Ya pasaron más de " + DIAS_PARA_REABRIR + " días desde el cierre del reporte " + numero);
        }

        String realizadoPor = usuario != null ? usuario : tiquete.getSolicitante();
        if (realizadoPor == null) {
            realizadoPor = "solicitante";
        }
        String responsable = tiquete.getResponsable() != null ? tiquete.getResponsable() : "sin asignar";

        // El movimiento queda en el historial con el motivo
        historialRepository.save(new HistorialAsignacion(
                tiquete,
                realizadoPor,
                tiquete.getResponsable(),
                responsable,
                EstadoTiquete.CERRADO,
                ahora,
                motivo.trim()));

        tiquete.setEstado(EstadoTiquete.ASIGNADO);
        tiquete.setFechaCierre(null);
        Tiquete guardado = tiqueteRepository.save(tiquete);

        // RF-06: el cambio CERRADO -> ASIGNADO también se publica
        publicadorEventos.publicarCambioDeEstado(guardado, EstadoTiquete.CERRADO);
        return TiqueteResponse.desde(guardado);
    }
}
