package co.edu.univalle.plazos.evento;

import static org.assertj.core.api.Assertions.assertThat;

import co.edu.univalle.plazos.dto.TableroResponse;
import co.edu.univalle.plazos.repository.EntradaTableroRepository;
import co.edu.univalle.plazos.service.TableroService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ConsumidorTiquetesTest {

    @Autowired
    private ConsumidorTiquetes consumidor;

    @Autowired
    private TableroService tableroService;

    @Autowired
    private EntradaTableroRepository repositorio;

    @BeforeEach
    void limpiar() {
        repositorio.deleteAll();
    }

    @Test
    void registraEnTableroYLoSacaCuandoPasaAResueltoOCerrado() {
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 6, 10, 0);
        LocalDateTime vencimiento = ahora.plusHours(4);

        consumidor.alCambiarEstado(new TiqueteCambioDeEstado(
                101L, null, "ABIERTO", "RED", "ALTA", vencimiento, ahora));

        TableroResponse tablero = tableroService.armarTablero(ahora);
        assertThat(tablero.venceHoy()).extracting("numeroTiquete").containsExactly(101L);

        consumidor.alCambiarEstado(new TiqueteCambioDeEstado(
                101L, "EN_PROGRESO", "RESUELTO", "RED", "ALTA", vencimiento, ahora.plusHours(1)));

        TableroResponse trasResolver = tableroService.armarTablero(ahora);
        assertThat(trasResolver.vencidos()).isEmpty();
        assertThat(trasResolver.venceHoy()).isEmpty();
        assertThat(trasResolver.venceEstaSemana()).isEmpty();
    }

    @Test
    void sacaDelTableroSiLlegaResueltoSinVencimientoYReapareceAlReabrir() {
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 6, 10, 0);
        LocalDateTime vencimiento = ahora.plusDays(2);

        consumidor.alCambiarEstado(new TiqueteCambioDeEstado(
                202L, "ABIERTO", "ASIGNADO", "SOFTWARE", "MEDIA", vencimiento, ahora));
        assertThat(tableroService.armarTablero(ahora).venceEstaSemana())
                .extracting("numeroTiquete").containsExactly(202L);

        consumidor.alCambiarEstado(new TiqueteCambioDeEstado(
                202L, "RESUELTO", "CERRADO", "SOFTWARE", "MEDIA", null, ahora.plusHours(2)));
        assertThat(tableroService.armarTablero(ahora).venceEstaSemana()).isEmpty();

        consumidor.alCambiarEstado(new TiqueteCambioDeEstado(
                202L, "CERRADO", "ASIGNADO", "SOFTWARE", "MEDIA", vencimiento, ahora.plusHours(3)));
        assertThat(tableroService.armarTablero(ahora).venceEstaSemana())
                .extracting("numeroTiquete").containsExactly(202L);
    }
}
