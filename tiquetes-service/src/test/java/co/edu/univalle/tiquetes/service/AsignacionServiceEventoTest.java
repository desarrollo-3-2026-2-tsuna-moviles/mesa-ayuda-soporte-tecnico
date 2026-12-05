package co.edu.univalle.tiquetes.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.AsignarTiqueteRequest;
import co.edu.univalle.tiquetes.evento.PublicadorEventos;
import co.edu.univalle.tiquetes.repository.HistorialAsignacionRepository;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifica que AsignacionService publique el evento solo cuando cambia el estado del reporte. */
class AsignacionServiceEventoTest {

    private TiqueteRepository tiqueteRepository;
    private HistorialAsignacionRepository historialRepository;
    private PublicadorEventos publicadorEventos;
    private AsignacionService servicio;

    @BeforeEach
    void preparar() {
        tiqueteRepository = mock(TiqueteRepository.class);
        historialRepository = mock(HistorialAsignacionRepository.class);
        publicadorEventos = mock(PublicadorEventos.class);
        when(tiqueteRepository.save(any(Tiquete.class))).thenAnswer(inv -> inv.getArgument(0));
        servicio = new AsignacionService(tiqueteRepository, historialRepository, publicadorEventos);
    }

    private Tiquete tiqueteEnEstado(EstadoTiquete estado, String responsable) {
        Tiquete t = new Tiquete();
        t.setTitulo("Sin red");
        t.setDescripcion("No conecta");
        t.setCategoria(Categoria.RED);
        t.setPrioridad(Prioridad.ALTA);
        t.setEstado(estado);
        t.setResponsable(responsable);
        t.setFechaCreacion(LocalDateTime.now());
        return t;
    }

    @Test
    void asignarTiqueteAbiertoPublicaCambioDeEstado() {
        Tiquete tiquete = tiqueteEnEstado(EstadoTiquete.ABIERTO, null);
        when(tiqueteRepository.findById(10L)).thenReturn(Optional.of(tiquete));

        servicio.asignar(10L, new AsignarTiqueteRequest("agente1", "agente1"));

        verify(publicadorEventos).publicarCambioDeEstado(tiquete, EstadoTiquete.ABIERTO);
    }

    @Test
    void reasignarTiqueteYaAsignadoNoPublicaCambioDeEstado() {
        Tiquete tiquete = tiqueteEnEstado(EstadoTiquete.ASIGNADO, "agente1");
        when(tiqueteRepository.findById(10L)).thenReturn(Optional.of(tiquete));

        servicio.asignar(10L, new AsignarTiqueteRequest("agente2", "agente1"));

        verify(publicadorEventos, never()).publicarCambioDeEstado(any(), any());
    }
}
