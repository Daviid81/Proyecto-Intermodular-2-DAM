package es.dam.controlparental.service;
import es.dam.controlparental.dao.*;
import es.dam.controlparental.dto.*;
import es.dam.controlparental.exception.*;
import es.dam.controlparental.model.Opcion;
import es.dam.controlparental.model.Pregunta;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OpcionServiceTest {
    private final OpcionDao dao = mock(OpcionDao.class);
    private final PreguntaDao padre = mock(PreguntaDao.class);
    private final OpcionService servicio = new OpcionService(dao, padre);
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
        assertThrows(NoEncontradoException.class, () -> servicio.listarPorPregunta(1L));
    }

    @Test void rechazaTextoDeOpcionNoRepresentable() {
        when(padre.buscarPorId(1L)).thenReturn(Optional.of(
                new Pregunta(1L, 3L, 1L, "PROPIA", "Enunciado", "Justificación", null, null)));
        when(dao.buscarPorId(2L)).thenReturn(Optional.of(new Opcion(2L, 1L, "Opción", false)));

        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.crear(1L, new OpcionCrearDto("Op\u0000ción", true)));
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.actualizar(2L, new OpcionActualizarDto("Texto\u0000", false)));
        verify(dao).buscarPorId(2L);
        verifyNoMoreInteractions(dao);
    }

    @Test void aceptaHastaDoscientosCincuentaYCincoCaracteresUnicodeEnElTexto() {
        String texto = "😀".repeat(255);
        when(padre.buscarPorId(1L)).thenReturn(Optional.of(
                new Pregunta(1L, 3L, 1L, "PROPIA", "Enunciado", "Justificación", null, null)));
        when(dao.insertar(any(Opcion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertEquals(texto, servicio.crear(1L, new OpcionCrearDto(texto, true)).texto());
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.crear(1L, new OpcionCrearDto(texto + "😀", false)));
        verify(dao).insertar(any(Opcion.class));
    }

    @Test void devuelveNoEncontradoSiSeBorraLaPreguntaDuranteElAlta() {
        when(padre.buscarPorId(1L)).thenReturn(Optional.of(
                new Pregunta(1L, 3L, 1L, "PROPIA", "Enunciado", "Justificación", null, null)));
        when(dao.insertar(any(Opcion.class))).thenThrow(new DataIntegrityViolationException(
                "Clave foránea", new SQLException("Pregunta inexistente", "23503")));

        assertThrows(NoEncontradoException.class,
                () -> servicio.crear(1L, new OpcionCrearDto("Opción", false)));
    }
}
