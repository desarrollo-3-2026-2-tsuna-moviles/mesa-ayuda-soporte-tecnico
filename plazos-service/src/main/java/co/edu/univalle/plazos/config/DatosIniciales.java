package co.edu.univalle.plazos.config;

import co.edu.univalle.plazos.domain.Categoria;
import co.edu.univalle.plazos.domain.Compromiso;
import co.edu.univalle.plazos.domain.Prioridad;
import co.edu.univalle.plazos.repository.CompromisoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga la tabla de compromisos la primera vez que arranca el servicio.
 * Horas base por categoría, ajustadas por prioridad.
 * TODO (semana 1, tarea 4): el equipo reemplaza estas horas por las definitivas.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final CompromisoRepository repository;

    public DatosIniciales(CompromisoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return; // ya hay datos, no se vuelven a cargar
        }
        for (Categoria categoria : Categoria.values()) {
            for (Prioridad prioridad : Prioridad.values()) {
                int horas = horasBase(categoria) * factor(prioridad) / 4;
                repository.save(new Compromiso(categoria, prioridad, Math.max(horas, 1)));
            }
        }
    }

    // Horas para prioridad MEDIA
    private int horasBase(Categoria categoria) {
        switch (categoria) {
            case RED:      return 8;
            case ACCESOS:  return 8;
            case SOFTWARE: return 24;
            case HARDWARE: return 24;
            default:       return 48;
        }
    }

    // CRITICA = 1/4, ALTA = 1/2, MEDIA = 1, BAJA = 2  (expresado en cuartos)
    private int factor(Prioridad prioridad) {
        switch (prioridad) {
            case CRITICA: return 1;
            case ALTA:    return 2;
            case MEDIA:   return 4;
            default:      return 8;
        }
    }
}
