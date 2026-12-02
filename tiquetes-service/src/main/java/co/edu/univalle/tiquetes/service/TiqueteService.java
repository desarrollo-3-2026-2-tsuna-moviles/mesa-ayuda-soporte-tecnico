package co.edu.univalle.tiquetes.service;

import co.edu.univalle.tiquetes.domain.EstadoTiquete;
import co.edu.univalle.tiquetes.domain.Tiquete;
import co.edu.univalle.tiquetes.dto.CrearTiqueteRequest;
import co.edu.univalle.tiquetes.dto.TiqueteResponse;
import co.edu.univalle.tiquetes.exception.RecursoNoEncontradoException;
import co.edu.univalle.tiquetes.repository.TiqueteRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TiqueteService {

    private final TiqueteRepository repositorio;

    public TiqueteService(TiqueteRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** RF-01: el sistema asigna número (id), fecha de creación y estado inicial. */
    public TiqueteResponse crear(CrearTiqueteRequest datos) {
        Tiquete tiquete = new Tiquete();
        tiquete.setTitulo(datos.titulo().trim());
        tiquete.setDescripcion(datos.descripcion().trim());
        tiquete.setCategoria(datos.categoria());
        tiquete.setPrioridad(datos.prioridad());
        tiquete.setEstado(EstadoTiquete.ABIERTO);
        tiquete.setFechaCreacion(LocalDateTime.now());

        Tiquete guardado = repositorio.save(tiquete);
        return TiqueteResponse.desde(guardado);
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
