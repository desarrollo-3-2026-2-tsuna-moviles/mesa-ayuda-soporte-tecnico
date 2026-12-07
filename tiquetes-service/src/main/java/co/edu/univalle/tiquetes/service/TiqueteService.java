package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.client.CompromisoDto;
import co.edu.univalle.tiquetes.client.PlazosClient;
import co.edu.univalle.tiquetes.domain.CalculadoraVencimiento;
import co.edu.univalle.tiquetes.domain.Categoria;
import co.edu.univalle.tiquetes.domain.EstadoPlazo;
import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Prioridad;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.CrearTiqueteRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.evento.PublicadorEventos;
import co.edu.univalle.tiquetes.exception.AccesoDenegadoException;
import co.edu.univalle.tiquetes.exception.PlazosNoDisponibleException;
import co.edu.univalle.tiquetes.exception.RecursoNoEncontradoException;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import co.edu.univalle.tiquetes.repository.TiqueteSpecifications;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class TiqueteService {

    private static final Logger log = LoggerFactory.getLogger(TiqueteService.class);

    private final TiqueteRepository repositorio;
    private final PlazosClient plazosClient;
    private final PublicadorEventos publicadorEventos;
    private final CalculadoraVencimiento calculadora = new CalculadoraVencimiento();

    public TiqueteService(TiqueteRepository repositorio, PlazosClient plazosClient) {
        this(repositorio, plazosClient, null);
    }

    @Autowired
    public TiqueteService(
            TiqueteRepository repositorio,
            PlazosClient plazosClient,
            PublicadorEventos publicadorEventos) {
        this.repositorio = repositorio;
        this.plazosClient = plazosClient;
        this.publicadorEventos = publicadorEventos;
    }

    /**
     * RF-01: el sistema asigna número (id), fecha de creación y estado inicial.
     * RF-03: pide a plazos-service las horas de respuesta y guarda el vencimiento.
     * RQ-01: si plazos-service no responde, el reporte se guarda igual con plazo PENDIENTE.
     */
    public TiqueteResponse crear(CrearTiqueteRequest datos) {
        return crear(datos, null);
    }

    /** SCRUM-34: igual que crear(datos), pero guarda quién registró el reporte. */
    public TiqueteResponse crear(CrearTiqueteRequest datos, String solicitante) {
        Tiquete tiquete = new Tiquete();
        tiquete.setSolicitante(solicitante);
        tiquete.setTitulo(datos.titulo().trim());
        tiquete.setDescripcion(datos.descripcion().trim());
        tiquete.setCategoria(datos.categoria());
        tiquete.setPrioridad(datos.prioridad());
        tiquete.setEstado(EstadoTiquete.ABIERTO);
        tiquete.setFechaCreacion(LocalDateTime.now());
        tiquete.setEstadoPlazo(EstadoPlazo.PENDIENTE);

        try {
            completarPlazo(tiquete);
        } catch (PlazosNoDisponibleException ex) {
            log.warn("Reporte guardado con plazo pendiente: {}", ex.getMessage());
        }

        Tiquete guardado = repositorio.save(tiquete);
        if (publicadorEventos != null && guardado.getVencimiento() != null) {
            publicadorEventos.publicarCambioDeEstado(guardado, null);
        }
        return TiqueteResponse.desde(guardado);
    }

    /**
     * RQ-01: recorre los reportes con plazo PENDIENTE y les calcula el vencimiento.
     * Si plazos-service sigue caído se detiene en el primero (no tiene sentido
     * esperar el timeout por cada reporte) y lo intenta en la siguiente vuelta.
     *
     * @return cuántos reportes quedaron con plazo CALCULADO en esta vuelta
     */
    public int reintentarPendientes() {
        List<Tiquete> pendientes = repositorio.findByEstadoPlazoOrderByIdAsc(EstadoPlazo.PENDIENTE);
        int completados = 0;
        for (Tiquete tiquete : pendientes) {
            try {
                completarPlazo(tiquete);
                Tiquete actualizado = repositorio.save(tiquete);
                if (publicadorEventos != null && actualizado.getVencimiento() != null) {
                    publicadorEventos.publicarCambioDeEstado(actualizado, actualizado.getEstado());
                }
                completados++;
            } catch (PlazosNoDisponibleException ex) {
                log.info("plazos-service sigue sin responder; quedan {} reportes pendientes",
                        pendientes.size() - completados);
                break;
            }
        }
        return completados;
    }

    /** Pide el compromiso a plazos-service y deja el plazo CALCULADO. */
    private void completarPlazo(Tiquete tiquete) {
        CompromisoDto compromiso = plazosClient.obtenerCompromiso(
                tiquete.getCategoria().name(),
                tiquete.getPrioridad().name());
        tiquete.setVencimiento(
                calculadora.calcularVencimiento(tiquete.getFechaCreacion(), compromiso.horasRespuesta()));
        tiquete.setEstadoPlazo(EstadoPlazo.CALCULADO);
    }

    public TiqueteResponse buscarPorNumero(Long numero) {
        return buscarPorNumero(numero, null);
    }

    /**
     * SCRUM-34: si soloDe no es null (solicitante), el reporte tiene que ser suyo.
     */
    public TiqueteResponse buscarPorNumero(Long numero, String soloDe) {
        Tiquete tiquete = repositorio.findById(numero)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el reporte " + numero));
        if (soloDe != null && !soloDe.equals(tiquete.getSolicitante())) {
            throw new AccesoDenegadoException("El reporte " + numero + " no es tuyo");
        }
        return TiqueteResponse.desde(tiquete);
    }

    public Page<TiqueteResponse> listar(
            EstadoTiquete estado,
            Categoria categoria,
            Prioridad prioridad,
            String responsable,
            Pageable pageable) {
        return listar(estado, categoria, prioridad, responsable, null, pageable);
    }

    /** SCRUM-34: si soloDe no es null (solicitante), solo se listan sus reportes. */
    public Page<TiqueteResponse> listar(
            EstadoTiquete estado,
            Categoria categoria,
            Prioridad prioridad,
            String responsable,
            String soloDe,
            Pageable pageable) {
        Specification<Tiquete> filtro = TiqueteSpecifications.conFiltros(
                estado, categoria, prioridad, responsable, soloDe);
        return repositorio.findAll(filtro, pageable).map(TiqueteResponse::desde);
    }
}
