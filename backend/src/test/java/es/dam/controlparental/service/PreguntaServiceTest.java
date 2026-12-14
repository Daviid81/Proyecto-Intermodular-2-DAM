package es.dam.controlparental.service;
import es.dam.controlparental.dao.*;
import es.dam.controlparental.dto.*;
import es.dam.controlparental.exception.*;
import es.dam.controlparental.model.Pregunta;
import es.dam.controlparental.model.Repositorio;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreguntaServiceTest {
    private final PreguntaDao dao = mock(PreguntaDao.class);
    private final RepositorioDao padre = mock(RepositorioDao.class);
    private final PreguntaService servicio = new PreguntaService(dao, padre);
    @Test void rechazaDatosNulos() {
        assertThrows(SolicitudInvalidaException.class, () -> servicio.crear(1L, null));
        verifyNoInteractions(dao, padre);
    }
    @Test void noEncuentraRegistro() {
        when(dao.buscarPorId(1L)).thenReturn(Optional.empty());
        assertThrows(NoEncontradoException.class, () -> servicio.obtener(1L));
    }
    @Test void noEncuentraPadre() {
        when(padre.buscarPorId(1L)).thenReturn(Optional.empty());
        assertThrows(NoEncontradoException.class, () -> servicio.listarPorRepositorio(1L));
    }

    @Test void rechazaEnunciadoOJustificacionNoRepresentables() {
        when(padre.buscarPorId(3L)).thenReturn(Optional.of(
                new Repositorio(3L, 1L, "Personalizado", null, false, false)));
        when(dao.buscarPorId(1L)).thenReturn(Optional.of(
                new Pregunta(1L, 3L, 1L, "PROPIA", "Enunciado", "Justificación", null, null)));

        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.crear(3L, new PreguntaCrearDto("Enunciado\u0000", "Justificación", null)));
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.crear(3L, new PreguntaCrearDto("Enunciado", "Justi\u0000ficación", null)));
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.actualizar(1L, new PreguntaActualizarDto("Enunciado\u0000", "Justificación", null)));
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.actualizar(1L, new PreguntaActualizarDto("Enunciado", "Justi\u0000ficación", null)));
        verify(dao, times(2)).buscarPorId(1L);
        verifyNoMoreInteractions(dao);
    }

    @Test void devuelveNoEncontradoSiSeBorraElRepositorioDuranteElAlta() {
        when(padre.buscarPorId(3L)).thenReturn(Optional.of(
                new Repositorio(3L, 1L, "Personalizado", null, false, false)));
        when(dao.insertar(any(Pregunta.class))).thenThrow(new DataIntegrityViolationException(
                "Clave foránea", new SQLException("Repositorio inexistente", "23503")));

        assertThrows(NoEncontradoException.class,
                () -> servicio.crear(3L, new PreguntaCrearDto("Enunciado", "Justificación", null)));
    }
}
