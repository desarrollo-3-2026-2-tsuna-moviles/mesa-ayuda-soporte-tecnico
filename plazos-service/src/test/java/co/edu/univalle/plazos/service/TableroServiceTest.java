package co.edu.univalle.plazos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import co.edu.univalle.plazos.domain.EntradaTablero;
import co.edu.univalle.plazos.dto.EntradaTableroResponse;
import co.edu.univalle.plazos.dto.TableroResponse;
import co.edu.univalle.plazos.repository.EntradaTableroRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Criterio de RF-07: cada reporte sembrado aparece en una sola lista y el
 * tiempo restante coincide con vencimiento - hora del servidor.
 */
class TableroServiceTest {

    // Hora fija del "servidor": miércoles 3 de diciembre de 2026, 10:00
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 3, 10, 0);

    private EntradaTableroRepository repositorio;
    private TableroService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(EntradaTableroRepository.class);
        servicio = new TableroService(repositorio);

        List<EntradaTablero> sembrados = new ArrayList<>();
        sembrados.add(entrada(1L, AHORA.minusHours(2), "ABIERTO"));       // vencido
        sembrados.add(entrada(2L, AHORA.plusHours(3), "ASIGNADO"));       // hoy (13:00)
        sembrados.add(entrada(3L, AHORA.plusDays(2), "EN_PROGRESO"));     // esta semana
        sembrados.add(entrada(4L, AHORA.plusDays(20), "ABIERTO"));        // fuera del tablero
        sembrados.add(entrada(5L, AHORA.minusHours(5), "RESUELTO"));      // resuelto: no sale
        sembrados.add(entrada(6L, AHORA.plusHours(13).plusMinutes(59), "ABIERTO")); // 23:59 de hoy
        sembrados.add(entrada(7L, AHORA.plusHours(14), "ABIERTO"));       // 00:00 de mañana → semana
        when(repositorio.findAll()).thenReturn(sembrados);
    }

    private EntradaTablero entrada(Long numero, LocalDateTime vencimiento, String estado) {
        EntradaTablero e = new EntradaTablero();
        e.setNumeroTiquete(numero);
        e.setVencimiento(vencimiento);
        e.setEstadoTiquete(estado);
        return e;
    }

    private List<Long> numeros(List<EntradaTableroResponse> lista) {
        List<Long> numeros = new ArrayList<>();
        for (EntradaTableroResponse e : lista) {
            numeros.add(e.numeroTiquete());
        }
        return numeros;
    }

    @Test
    void cadaReporteQuedaEnSuLista() {
        TableroResponse t = servicio.armarTablero(AHORA);

        assertEquals(List.of(1L), numeros(t.vencidos()));
        assertEquals(List.of(2L, 6L), numeros(t.venceHoy()));
        assertEquals(List.of(7L, 3L), numeros(t.venceEstaSemana()));
    }

    @Test
    void ningunReporteApareceEnDosListas() {
        TableroResponse t = servicio.armarTablero(AHORA);
        List<Long> todos = new ArrayList<>();
        todos.addAll(numeros(t.vencidos()));
        todos.addAll(numeros(t.venceHoy()));
        todos.addAll(numeros(t.venceEstaSemana()));

        assertEquals(todos.size(), todos.stream().distinct().count());
        assertTrue(!todos.contains(5L), "Un reporte RESUELTO no debe salir en el tablero");
    }

    @Test
    void tiempoRestanteEsVencimientoMenosHoraDelServidor() {
        TableroResponse t = servicio.armarTablero(AHORA);

        EntradaTableroResponse hoy = t.venceHoy().get(0);
        assertEquals(180, hoy.minutosRestantes());
        assertEquals("3 h 0 min", hoy.tiempoRestante());

        EntradaTableroResponse vencido = t.vencidos().get(0);
        assertEquals(-120, vencido.minutosRestantes());
        assertEquals("vencido hace 2 h 0 min", vencido.tiempoRestante());
    }
}
