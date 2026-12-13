package es.dam.controlparental.service;

import es.dam.controlparental.dao.*;
import es.dam.controlparental.dto.*;
import es.dam.controlparental.exception.*;
import es.dam.controlparental.model.*;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class RepositorioService {
    private final RepositorioDao dao;
    private final TutorDao tutorDao;
    public RepositorioService(RepositorioDao dao, TutorDao tutorDao) {
        this.dao = dao;
        this.tutorDao = tutorDao;
    }
    public RepositorioRespuestaDto crear(long idTutor, RepositorioCrearDto datos) {
        if (datos == null) throw new SolicitudInvalidaException("Faltan datos");
        tutorDao.buscarPorId(idTutor).orElseThrow(() -> new NoEncontradoException("Tutor no encontrado"));
        
        
        try { return aRespuesta(dao.insertar(new Repositorio(null, idTutor, texto(datos.nombre(), 80), datos.descripcion(), Boolean.TRUE.equals(datos.predeterminado()), false))); }
        catch (DuplicateKeyException e) { throw new ConflictoException("Ya existe un registro incompatible"); }
    }
    public List<RepositorioRespuestaDto> listarPorTutor(long idTutor) {
        tutorDao.buscarPorId(idTutor).orElseThrow(() -> new NoEncontradoException("Tutor no encontrado"));
        return dao.listarPorTutor(idTutor).stream().map(this::aRespuesta).toList();
    }
    public RepositorioRespuestaDto obtener(long id) { return aRespuesta(buscar(id)); }
    public RepositorioRespuestaDto actualizar(long id, RepositorioActualizarDto datos) {
        if (datos == null) throw new SolicitudInvalidaException("Faltan datos");
        Repositorio actual = buscar(id);
        if (actual.getEsIa()) throw new SolicitudInvalidaException("El repositorio IA no se modifica por esta API");
        
        try {
            if (dao.actualizar(id, texto(datos.nombre(), 80), datos.descripcion(), Boolean.TRUE.equals(datos.predeterminado())) == 0) throw new NoEncontradoException("Repositorio no encontrado");
        } catch (DuplicateKeyException e) { throw new ConflictoException("Ya existe un registro incompatible"); }
        return obtener(id);
    }
    public void borrar(long id) {
        Repositorio actual = buscar(id);
        if (actual.getEsIa()) throw new SolicitudInvalidaException("El repositorio IA no se modifica por esta API");
        if (dao.borrar(id) == 0) throw new NoEncontradoException("Repositorio no encontrado");
    }
    private Repositorio buscar(long id) { return dao.buscarPorId(id).orElseThrow(() -> new NoEncontradoException("Repositorio no encontrado")); }

    private String texto(String valor, int max) {
        if (valor == null || valor.isBlank()) throw new SolicitudInvalidaException("El texto es obligatorio");
        String limpio = valor.trim();
        if (max > 0 && limpio.length() > max) throw new SolicitudInvalidaException("Texto demasiado largo");
        return limpio;
    }
    private RepositorioRespuestaDto aRespuesta(Repositorio modelo) {
        return new RepositorioRespuestaDto(modelo.getId(), modelo.getIdTutor(), modelo.getNombre(), modelo.getDescripcion(), modelo.getPredeterminado(), modelo.getEsIa());
    }
}
