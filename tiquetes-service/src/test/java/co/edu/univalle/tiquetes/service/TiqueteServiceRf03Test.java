package co.edu.univalle.tiquetes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import co.edu.univalle.tiquetes.client.CompromisoDto;
import co.edu.univalle.tiquetes.client.PlazosClient;
import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.CrearTiqueteRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.exception.PlazosNoDisponibleException;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Criterio de RF-03: para tres combinaciones de categoría y prioridad,
 * el vencimiento guardado coincide con la tabla de compromisos.
 */
class TiqueteServiceRf03Test {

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

    private TiqueteResponse crear(Categoria categoria, Prioridad prioridad, int horasEnTabla) {
        when(plazosClient.obtenerCompromiso(categoria.name(), prioridad.name()))
                .thenReturn(new CompromisoDto(categoria.name(), prioridad.name(), horasEnTabla));
        return servicio.crear(new CrearTiqueteRequest("Falla", "Descripción", categoria, prioridad));
    }

    private long horasEntre(TiqueteResponse r) {
        return Duration.between(r.fechaCreacion(), r.vencimiento()).toHours();
    }

    @Test
    void hardwareCriticaVenceSegunLaTabla() {
        assertEquals(4, horasEntre(crear(Categoria.HARDWARE, Prioridad.CRITICA, 4)));
    }

    @Test
    void redAltaVenceSegunLaTabla() {
        assertEquals(8, horasEntre(crear(Categoria.RED, Prioridad.ALTA, 8)));
    }

    @Test
    void softwareBajaVenceSegunLaTabla() {
        assertEquals(72, horasEntre(crear(Categoria.SOFTWARE, Prioridad.BAJA, 72)));
    }

    @Test
    void conPlazosCaidoElReporteSeGuardaSinVencimiento() {
        when(plazosClient.obtenerCompromiso(any(), any()))
                .thenThrow(new PlazosNoDisponibleException("plazos-service no respondió"));

        TiqueteResponse r = servicio.crear(
                new CrearTiqueteRequest("Falla", "Descripción", Categoria.RED, Prioridad.MEDIA));

        assertEquals("ABIERTO", r.estado());
        assertNull(r.vencimiento());
    }
}
