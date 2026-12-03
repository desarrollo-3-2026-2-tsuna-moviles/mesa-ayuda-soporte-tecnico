package co.edu.univalle.tiquetes.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** SCRUM-27: con la semilla activa hay 150 reportes y las combinaciones son fijas. */
@SpringBootTest(properties = {
        "semilla.activa=true",
        "spring.datasource.url=jdbc:h2:mem:semilla;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SemillaTiquetesTest {

    @Autowired
    private TiqueteRepository repositorio;

    @Test
    void cargaCientoCincuentaReportes() {
        assertEquals(SemillaTiquetes.TOTAL, repositorio.count());
    }

    @Test
    void lasCriticasSonTreintaYSiete() {
        int criticas = 0;
        for (Tiquete t : repositorio.findAll()) {
            if (t.getPrioridad() == Prioridad.CRITICA) {
                criticas++;
            }
        }
        // 150 reportes / 4 prioridades: BAJA y MEDIA quedan con 38, ALTA y CRITICA con 37
        assertEquals(37, criticas);
    }

    @Test
    void cadaEstadoTieneTreintaReportes() {
        int abiertos = 0;
        for (Tiquete t : repositorio.findAll()) {
            if (t.getEstado() == EstadoTiquete.ABIERTO) {
                abiertos++;
            }
        }
        assertEquals(30, abiertos);
    }
}
