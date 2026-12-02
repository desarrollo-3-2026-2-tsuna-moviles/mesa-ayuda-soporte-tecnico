package co.edu.univalle.tiquetes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.univalle.tiquetes.client.CompromisoDto;
import co.edu.univalle.tiquetes.client.PlazosClient;
import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoPlazo;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.CrearTiqueteRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.exception.PlazosNoDisponibleException;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RQ-01: plazo pendiente cuando plazos-service está caído y reintento cuando vuelve. */
class TiqueteServiceRq01Test {

    private TiqueteRepository repositorio;
    private PlazosClient plazosClient;
    private TiqueteService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(TiqueteRepository.class);
        plazosClient = mock(PlazosClient.class);
        when(repositorio.save(any(Tiquete.class))).thenAnswer(inv -> inv.getArgument(0));
        servicio = new TiqueteService(repositorio, plazosClient);
    }

    private Tiquete pendiente(Categoria categoria, Prioridad prioridad) {
        Tiquete t = new Tiquete();
        t.setTitulo("Falla");
        t.setDescripcion("Descripción");
        t.setCategoria(categoria);
        t.setPrioridad(prioridad);
        t.setEstado(EstadoTiquete.ABIERTO);
        t.setFechaCreacion(LocalDateTime.now());
        t.setEstadoPlazo(EstadoPlazo.PENDIENTE);
        return t;
    }

    @Test
    void conPlazosCaidoElReporteQuedaPendiente() {
        when(plazosClient.obtenerCompromiso(any(), any()))
                .thenThrow(new PlazosNoDisponibleException("plazos-service no respondió"));

        TiqueteResponse r = servicio.crear(
                new CrearTiqueteRequest("Falla", "Descripción", Categoria.RED, Prioridad.ALTA));

        assertEquals("PENDIENTE", r.estadoPlazo());
        assertNull(r.vencimiento());
    }

    @Test
    void conPlazosArribaElReporteQuedaCalculado() {
        when(plazosClient.obtenerCompromiso("RED", "ALTA")).thenReturn(new CompromisoDto("RED", "ALTA", 8));

        TiqueteResponse r = servicio.crear(
                new CrearTiqueteRequest("Falla", "Descripción", Categoria.RED, Prioridad.ALTA));

        assertEquals("CALCULADO", r.estadoPlazo());
        assertEquals(8, Duration.between(r.fechaCreacion(), r.vencimiento()).toHours());
    }

    @Test
    void cuandoPlazosVuelveElReintentoCompletaLosPendientes() {
        Tiquete a = pendiente(Categoria.RED, Prioridad.ALTA);
        Tiquete b = pendiente(Categoria.HARDWARE, Prioridad.CRITICA);
        when(repositorio.findByEstadoPlazoOrderByIdAsc(EstadoPlazo.PENDIENTE)).thenReturn(List.of(a, b));
        when(plazosClient.obtenerCompromiso("RED", "ALTA")).thenReturn(new CompromisoDto("RED", "ALTA", 8));
        when(plazosClient.obtenerCompromiso("HARDWARE", "CRITICA"))
                .thenReturn(new CompromisoDto("HARDWARE", "CRITICA", 4));

        int completados = servicio.reintentarPendientes();

        assertEquals(2, completados);
        assertEquals(EstadoPlazo.CALCULADO, a.getEstadoPlazo());
        assertEquals(EstadoPlazo.CALCULADO, b.getEstadoPlazo());
        assertEquals(a.getFechaCreacion().plusHours(8), a.getVencimiento());
        assertEquals(b.getFechaCreacion().plusHours(4), b.getVencimiento());
    }

    @Test
    void siPlazosSigueCaidoNoSeTocaNada() {
        Tiquete a = pendiente(Categoria.RED, Prioridad.ALTA);
        when(repositorio.findByEstadoPlazoOrderByIdAsc(EstadoPlazo.PENDIENTE)).thenReturn(List.of(a));
        when(plazosClient.obtenerCompromiso(any(), any()))
                .thenThrow(new PlazosNoDisponibleException("plazos-service no respondió"));

        int completados = servicio.reintentarPendientes();

        assertEquals(0, completados);
        assertEquals(EstadoPlazo.PENDIENTE, a.getEstadoPlazo());
        verify(repositorio, never()).save(a);
    }
}
