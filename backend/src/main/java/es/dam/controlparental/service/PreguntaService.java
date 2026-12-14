package es.dam.controlparental.service;

import es.dam.controlparental.dao.*;
import es.dam.controlparental.dto.*;
import es.dam.controlparental.exception.*;
import es.dam.controlparental.model.*;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class PreguntaService {
    private final PreguntaDao dao;
    private final RepositorioDao repositorioDao;
    public PreguntaService(PreguntaDao dao, RepositorioDao repositorioDao) {
        this.dao = dao;
        this.repositorioDao = repositorioDao;
    }
    public PreguntaRespuestaDto crear(long idRepositorio, PreguntaCrearDto datos) {
        if (datos == null) throw new SolicitudInvalidaException("Faltan datos");
        Repositorio padre = repositorioDao.buscarPorId(idRepositorio).orElseThrow(() -> new NoEncontradoException("Repositorio no encontrado"));
        if (padre.getEsIa()) throw new SolicitudInvalidaException("No se pueden crear preguntas propias en el repositorio IA");
        if (datos.edadObjetivo() != null) throw new SolicitudInvalidaException("Una pregunta propia no tiene edad objetivo");
        String enunciado = TextoRepositorio.obligatorio(datos.enunciado(), 0);
        String justificacion = TextoRepositorio.obligatorio(datos.justificacion(), 0);
        try {
            return aRespuesta(dao.insertar(new Pregunta(null, idRepositorio, padre.getIdTutor(),
                    "PROPIA", enunciado, justificacion, null, null)));
        } catch (DuplicateKeyException e) {
            throw new ConflictoException("Ya existe un registro incompatible");
        } catch (DataIntegrityViolationException e) {
            throw ClaveForanea.padreNoEncontrado(e, "Repositorio no encontrado");
        }
    }
    public List<PreguntaRespuestaDto> listarPorRepositorio(long idRepositorio) {
        repositorioDao.buscarPorId(idRepositorio).orElseThrow(() -> new NoEncontradoException("Repositorio no encontrado"));
        return dao.listarPorRepositorio(idRepositorio).stream().map(this::aRespuesta).toList();
    }
    public PreguntaRespuestaDto obtener(long id) { return aRespuesta(buscar(id)); }
    public PreguntaRespuestaDto actualizar(long id, PreguntaActualizarDto datos) {
        if (datos == null) throw new SolicitudInvalidaException("Faltan datos");
        Pregunta actual = buscar(id);
        if ("GENERAL".equals(actual.getTipo())) throw new SolicitudInvalidaException("La pregunta IA no se modifica por esta API");
        if (datos.edadObjetivo() != null) throw new SolicitudInvalidaException("Una pregunta propia no tiene edad objetivo");
        String enunciado = TextoRepositorio.obligatorio(datos.enunciado(), 0);
        String justificacion = TextoRepositorio.obligatorio(datos.justificacion(), 0);
        try {
            if (dao.actualizar(id, enunciado, justificacion, null) == 0) {
                throw new NoEncontradoException("Pregunta no encontrado");
            }
        } catch (DuplicateKeyException e) { throw new ConflictoException("Ya existe un registro incompatible"); }
        return obtener(id);
    }
    public void borrar(long id) {
        Pregunta actual = buscar(id);
        if ("GENERAL".equals(actual.getTipo())) throw new SolicitudInvalidaException("La pregunta IA no se modifica por esta API");
        if (dao.borrar(id) == 0) throw new NoEncontradoException("Pregunta no encontrado");
    }
    private Pregunta buscar(long id) { return dao.buscarPorId(id).orElseThrow(() -> new NoEncontradoException("Pregunta no encontrado")); }
    private PreguntaRespuestaDto aRespuesta(Pregunta modelo) {
        return new PreguntaRespuestaDto(modelo.getId(), modelo.getIdRepositorio(), modelo.getIdTutor(), modelo.getTipo(), modelo.getEnunciado(), modelo.getJustificacion(), modelo.getEdadObjetivo(), modelo.getFechaCreacion());
    }
}
