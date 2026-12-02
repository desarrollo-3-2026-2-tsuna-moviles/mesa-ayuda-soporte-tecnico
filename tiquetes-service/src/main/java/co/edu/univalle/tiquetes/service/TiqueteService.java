package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.client.CompromisoDto;
import co.edu.univalle.tiquetes.client.PlazosClient;
import co.edu.univalle.tiquetes.domain.CalculadoraVencimiento;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.CrearTiqueteRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.exception.PlazosNoDisponibleException;
import co.edu.univalle.tiquetes.exception.RecursoNoEncontradoException;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TiqueteService {

    private static final Logger log = LoggerFactory.getLogger(TiqueteService.class);

    private final TiqueteRepository repositorio;
    private final PlazosClient plazosClient;
    private final CalculadoraVencimiento calculadora = new CalculadoraVencimiento();

    public TiqueteService(TiqueteRepository repositorio, PlazosClient plazosClient) {
        this.repositorio = repositorio;
        this.plazosClient = plazosClient;
    }

    /**
     * RF-01: el sistema asigna número (id), fecha de creación y estado inicial.
     * RF-03: pide a plazos-service las horas de respuesta y guarda el vencimiento.
     */
    public TiqueteResponse crear(CrearTiqueteRequest datos) {
        Tiquete tiquete = new Tiquete();
        tiquete.setTitulo(datos.titulo().trim());
        tiquete.setDescripcion(datos.descripcion().trim());
        tiquete.setCategoria(datos.categoria());
        tiquete.setPrioridad(datos.prioridad());
        tiquete.setEstado(EstadoTiquete.ABIERTO);
        tiquete.setFechaCreacion(LocalDateTime.now());
        tiquete.setVencimiento(calcularVencimiento(tiquete));

        Tiquete guardado = repositorio.save(tiquete);
        return TiqueteResponse.desde(guardado);
    }

    /**
     * Si plazos-service no responde, el reporte se guarda igual sin vencimiento
     * (RQ-01: registrar aunque plazos esté caído). La cola de reintento es SCRUM-25.
     */
    private LocalDateTime calcularVencimiento(Tiquete tiquete) {
        try {
            CompromisoDto compromiso = plazosClient.obtenerCompromiso(
                    tiquete.getCategoria().name(),
                    tiquete.getPrioridad().name());
            return calculadora.calcularVencimiento(tiquete.getFechaCreacion(), compromiso.horasRespuesta());
        } catch (PlazosNoDisponibleException ex) {
            log.warn("Reporte sin plazo: {}", ex.getMessage());
            return null;
        }
    }

    public TiqueteResponse buscarPorNumero(Long numero) {
        Tiquete tiquete = repositorio.findById(numero)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el reporte " + numero));
        return TiqueteResponse.desde(tiquete);
    }

    public List<TiqueteResponse> listar() {
        List<TiqueteResponse> respuesta = new ArrayList<>();
        for (Tiquete t : repositorio.findAll()) {
            respuesta.add(TiqueteResponse.desde(t));
        }
        return respuesta;
    }
}
