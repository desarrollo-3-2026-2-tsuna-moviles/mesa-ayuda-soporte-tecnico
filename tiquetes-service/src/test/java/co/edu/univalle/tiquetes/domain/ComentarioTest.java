package co.edu.univalle.tiquetes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ComentarioTest {

    @Test
    void creaComentarioRecortandoEspaciosYConSusDatosInmutables() {
        Tiquete tiquete = new Tiquete();
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 2, 17, 30);

        Comentario comentario = new Comentario(tiquete, "  solicitante1  ", "  Sigue fallando la red  ", fecha);

        assertThat(comentario.getTiquete()).isSameAs(tiquete);
        assertThat(comentario.getAutor()).isEqualTo("solicitante1");
        assertThat(comentario.getContenido()).isEqualTo("Sigue fallando la red");
        assertThat(comentario.getFechaCreacion()).isEqualTo(fecha);
    }

    @Test
    void rechazaAutorOContenidoEnBlanco() {
        Tiquete tiquete = new Tiquete();
        LocalDateTime fecha = LocalDateTime.now();

        assertThatThrownBy(() -> new Comentario(tiquete, "   ", "Contenido válido", fecha))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("autor");

        assertThatThrownBy(() -> new Comentario(tiquete, "agente1", "   ", fecha))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("contenido");
    }

    @Test
    void noExponeSettersPorqueEsInmutable() {
        boolean tieneSetters = Arrays.stream(Comentario.class.getDeclaredMethods())
                .map(Method::getName)
                .anyMatch(nombre -> nombre.startsWith("set"));

        assertThat(tieneSetters).isFalse();
    }
}
