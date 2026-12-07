package co.edu.univalle.plazos.service;

import co.edu.univalle.plazos.domain.EntradaTablero;
import co.edu.univalle.plazos.dto.EntradaTableroResponse;
import co.edu.univalle.plazos.dto.RegistrarEntradaRequest;
import co.edu.univalle.plazos.dto.TableroResponse;
import co.edu.univalle.plazos.repository.EntradaTableroRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TableroService {

    private final EntradaTableroRepository repositorio;

    public TableroService(EntradaTableroRepository repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Registra o actualiza un reporte en el tablero.
     * Lo usa PUT /api/tablero/{numero} y, desde RF-06, el consumidor del evento.
     */
    public void registrar(Long numeroTiquete, RegistrarEntradaRequest datos) {
        if (numeroTiquete == null || datos == null || datos.vencimiento() == null || datos.estadoTiquete() == null) {
            throw new IllegalArgumentException("Número, vencimiento y estado son obligatorios");
        }
        EntradaTablero entrada = repositorio.findByNumeroTiquete(numeroTiquete).orElse(new EntradaTablero());
        entrada.setNumeroTiquete(numeroTiquete);
        entrada.setVencimiento(datos.vencimiento());
        entrada.setEstadoTiquete(datos.estadoTiquete().trim().toUpperCase());
        repositorio.save(entrada);
    }

    /**
     * SCRUM-38 (RF-06): si llega un cambio de estado sin fecha de vencimiento
     * (por ejemplo, un reporte pendiente que se cierra), actualiza el estado si ya existía.
     */
    public void actualizarEstadoSiExiste(Long numeroTiquete, String estadoNuevo) {
        if (numeroTiquete == null || estadoNuevo == null || estadoNuevo.isBlank()) {
            return;
        }
        repositorio.findByNumeroTiquete(numeroTiquete).ifPresent(entrada -> {
            entrada.setEstadoTiquete(estadoNuevo.trim().toUpperCase());
            repositorio.save(entrada);
        });
    }

    public TableroResponse armarTablero() {
        return armarTablero(LocalDateTime.now());
    }

    /**
     * RF-07: reparte cada reporte en UNA sola lista según la hora del servidor.
     * - vencidos:          vencimiento antes de ahora
     * - venceHoy:          desde ahora hasta las 00:00 de mañana
     * - venceEstaSemana:   desde las 00:00 de mañana hasta dentro de 7 días
     * Los reportes RESUELTO o CERRADO no salen en el tablero.
     * Recibe la hora como parámetro para poder probarlo con una hora fija.
     */
    public TableroResponse armarTablero(LocalDateTime ahora) {
        LocalDateTime inicioDeManana = ahora.toLocalDate().plusDays(1).atStartOfDay();
        LocalDateTime finDeSemana = ahora.plusDays(7);

        List<EntradaTableroResponse> vencidos = new ArrayList<>();
        List<EntradaTableroResponse> venceHoy = new ArrayList<>();
        List<EntradaTableroResponse> venceEstaSemana = new ArrayList<>();

        for (EntradaTablero e : repositorio.findAll()) {
            if (estaCerrado(e.getEstadoTiquete())) {
                continue;
            }
            LocalDateTime v = e.getVencimiento();
            EntradaTableroResponse item = convertir(e, ahora);

            if (v.isBefore(ahora)) {
                vencidos.add(item);
            } else if (v.isBefore(inicioDeManana)) {
                venceHoy.add(item);
            } else if (v.isBefore(finDeSemana)) {
                venceEstaSemana.add(item);
            }
        }

        Comparator<EntradaTableroResponse> porVencimiento =
                Comparator.comparing(EntradaTableroResponse::vencimiento);
        vencidos.sort(porVencimiento);
        venceHoy.sort(porVencimiento);
        venceEstaSemana.sort(porVencimiento);

        return new TableroResponse(ahora, vencidos, venceHoy, venceEstaSemana);
    }

    private boolean estaCerrado(String estado) {
        return "RESUELTO".equals(estado) || "CERRADO".equals(estado);
    }

    /** tiempo restante = vencimiento - hora del servidor */
    private EntradaTableroResponse convertir(EntradaTablero e, LocalDateTime ahora) {
        long minutos = Duration.between(ahora, e.getVencimiento()).toMinutes();
        return new EntradaTableroResponse(e.getNumeroTiquete(), e.getVencimiento(), minutos, textoTiempo(minutos));
    }

    /** Ejemplos: "2 h 15 min", "vencido hace 1 h 5 min". */
    private String textoTiempo(long minutos) {
        long absoluto = Math.abs(minutos);
        String texto = (absoluto / 60) + " h " + (absoluto % 60) + " min";
        if (minutos < 0) {
            return "vencido hace " + texto;
        }
        return texto;
    }
}
