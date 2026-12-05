package co.edu.univalle.tiquetes.config;

import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoPlazo;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * SCRUM-27: carga 150 reportes de prueba para verificar la bandeja paginada (RF-04).
 *
 * Solo se ejecuta si semilla.activa=true (en Docker: variable SEMILLA_ACTIVA=true)
 * y solo si la tabla está vacía, para no duplicar datos.
 *
 * Los datos son fijos (no aleatorios): cada combinación de categoría, prioridad y
 * estado aparece siempre la misma cantidad de veces, así el filtro se puede comprobar.
 */
@Component
@ConditionalOnProperty(name = "semilla.activa", havingValue = "true")
public class SemillaTiquetes implements CommandLineRunner {

    public static final int TOTAL = 150;

    private static final Logger log = LoggerFactory.getLogger(SemillaTiquetes.class);

    private final TiqueteRepository repositorio;

    public SemillaTiquetes(TiqueteRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            log.info("Semilla omitida: ya hay {} reportes", repositorio.count());
            return;
        }

        Categoria[] categorias = Categoria.values();      // 5
        Prioridad[] prioridades = Prioridad.values();     // 4
        EstadoTiquete[] estados = EstadoTiquete.values(); // 5
        LocalDateTime ahora = LocalDateTime.now();

        List<Tiquete> lista = new ArrayList<>();
        for (int i = 0; i < TOTAL; i++) {
            Categoria categoria = categorias[i % categorias.length];
            Prioridad prioridad = prioridades[i % prioridades.length];
            EstadoTiquete estado = estados[(i / categorias.length) % estados.length];

            Tiquete t = new Tiquete();
            t.setTitulo("Reporte de prueba " + (i + 1));
            t.setDescripcion("Reporte generado por la semilla (" + categoria + ", " + prioridad + ")");
            t.setCategoria(categoria);
            t.setPrioridad(prioridad);
            t.setEstado(estado);
            // SCRUM-34: los reportes de la semilla quedan a nombre de los solicitantes de prueba
            t.setSolicitante(i % 2 == 0 ? "solicitante1" : "solicitante2");
            // Fechas repartidas hacia atrás: unos vencidos, otros por vencer
            t.setFechaCreacion(ahora.minusHours(i));
            t.setVencimiento(t.getFechaCreacion().plusHours(horasPorPrioridad(prioridad)));
            t.setEstadoPlazo(EstadoPlazo.CALCULADO);
            lista.add(t);
        }

        repositorio.saveAll(lista);
        log.info("Semilla cargada: {} reportes de prueba", TOTAL);
    }

    /** Horas de respuesta aproximadas de la tabla de compromisos, solo para datos de prueba. */
    private int horasPorPrioridad(Prioridad prioridad) {
        switch (prioridad) {
            case CRITICA:
                return 4;
            case ALTA:
                return 8;
            case MEDIA:
                return 24;
            default:
                return 72;
        }
    }
}
