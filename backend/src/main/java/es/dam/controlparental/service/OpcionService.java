package es.dam.controlparental.service;

import es.dam.controlparental.dao.*;
import es.dam.controlparental.dto.*;
import es.dam.controlparental.exception.*;
import es.dam.controlparental.model.*;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class OpcionService {
    private final OpcionDao dao;
    private final PreguntaDao preguntaDao;
    public OpcionService(OpcionDao dao, PreguntaDao preguntaDao) {
        this.dao = dao;
        this.preguntaDao = preguntaDao;
    }
    public OpcionRespuestaDto crear(long idPregunta, OpcionCrearDto datos) {
        if (datos == null) throw new SolicitudInvalidaException("Faltan datos");
        preguntaDao.buscarPorId(idPregunta).orElseThrow(() -> new NoEncontradoException("Pregunta no encontrado"));
        comprobarEditable(idPregunta);
        if (datos.esCorrecta() == null) throw new SolicitudInvalidaException("Indica si la opción es correcta");
        try { return aRespuesta(dao.insertar(new Opcion(null, idPregunta, texto(datos.texto(), 255), Boolean.TRUE.equals(datos.esCorrecta())))); }
        catch (DuplicateKeyException e) { throw new ConflictoException("Ya existe un registro incompatible"); }
    }
    public List<OpcionRespuestaDto> listarPorPregunta(long idPregunta) {
        preguntaDao.buscarPorId(idPregunta).orElseThrow(() -> new NoEncontradoException("Pregunta no encontrado"));
        return dao.listarPorPregunta(idPregunta).stream().map(this::aRespuesta).toList();
    }
    public OpcionRespuestaDto obtener(long id) { return aRespuesta(buscar(id)); }
    public OpcionRespuestaDto actualizar(long id, OpcionActualizarDto datos) {
        if (datos == null) throw new SolicitudInvalidaException("Faltan datos");
        Opcion actual = buscar(id);
        comprobarEditable(actual.getIdPregunta());
        if (datos.esCorrecta() == null) throw new SolicitudInvalidaException("Indica si la opción es correcta");
        try {
            if (dao.actualizar(id, texto(datos.texto(), 255), Boolean.TRUE.equals(datos.esCorrecta())) == 0) throw new NoEncontradoException("Opcion no encontrado");
        } catch (DuplicateKeyException e) { throw new ConflictoException("Ya existe un registro incompatible"); }
        return obtener(id);
    }
    public void borrar(long id) {
        Opcion actual = buscar(id);
        comprobarEditable(actual.getIdPregunta());
        if (dao.borrar(id) == 0) throw new NoEncontradoException("Opcion no encontrado");
    }
    private Opcion buscar(long id) { return dao.buscarPorId(id).orElseThrow(() -> new NoEncontradoException("Opcion no encontrado")); }
    private void comprobarEditable(long idPregunta) {
        Pregunta pregunta = preguntaDao.buscarPorId(idPregunta).orElseThrow(() -> new NoEncontradoException("Pregunta no encontrada"));
        if ("GENERAL".equals(pregunta.getTipo())) throw new SolicitudInvalidaException("Las opciones IA no se modifican por esta API");
    }

    private String texto(String valor, int max) {
        if (valor == null || valor.isBlank()) throw new SolicitudInvalidaException("El texto es obligatorio");
        String limpio = valor.trim();
        if (max > 0 && limpio.length() > max) throw new SolicitudInvalidaException("Texto demasiado largo");
        return limpio;
    }
    private OpcionRespuestaDto aRespuesta(Opcion modelo) {
        return new OpcionRespuestaDto(modelo.getId(), modelo.getIdPregunta(), modelo.getTexto(), modelo.getEsCorrecta());
    }
}
