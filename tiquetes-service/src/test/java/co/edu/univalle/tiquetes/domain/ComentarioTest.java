package co.edu.univalle.tiquetes.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** Pruebas unitarias de dominio para Comentario inmutable (RF-08 / RQ-02). */
class ComentarioTest {

    @Test
    void crearComentarioRecortaAutorYContenido() {
        Tiquete tiquete = new Tiquete();
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 2, 10, 0);

        Comentario comentario = new Comentario(tiquete, "  solicitante1  ", "  Se reinició el equipo  ", fecha);

        assertEquals(tiquete, comentario.getTiquete());
        assertEquals("solicitante1", comentario.getAutor());
        assertEquals("Se reinició el equipo", comentario.getContenido());
        assertEquals(fecha, comentario.getFechaCreacion());
    }

    @Test
    void rechazaAutorOContenidoEnBlanco() {
        Tiquete tiquete = new Tiquete();
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 2, 10, 0);

        assertThrows(IllegalArgumentException.class,
                () -> new Comentario(tiquete, "   ", "Texto válido", fecha));
        assertThrows(IllegalArgumentException.class,
                () -> new Comentario(tiquete, "agente1", "   ", fecha));
    }

    @Test
    void rechazaTiqueteOFechaNula() {
        Tiquete tiquete = new Tiquete();
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 2, 10, 0);

        assertThrows(NullPointerException.class,
                () -> new Comentario(null, "agente1", "Texto", fecha));
        assertThrows(NullPointerException.class,
                () -> new Comentario(tiquete, "agente1", "Texto", null));
    }

    @Test
    void entidadComentarioNoTieneSetters() {
        boolean tieneSetters = Arrays.stream(Comentario.class.getDeclaredMethods())
                .map(Method::getName)
                .anyMatch(nombre -> nombre.startsWith("set"));

        assertTrue(!tieneSetters, "Comentario no debe exponer métodos setter");
    }
}
