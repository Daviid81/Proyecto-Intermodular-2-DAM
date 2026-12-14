package es.dam.controlparental.service;
import es.dam.controlparental.dao.*;
import es.dam.controlparental.dto.*;
import es.dam.controlparental.exception.*;
import es.dam.controlparental.model.Repositorio;
import es.dam.controlparental.model.Tutor;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepositorioServiceTest {
    private final RepositorioDao dao = mock(RepositorioDao.class);
    private final TutorDao padre = mock(TutorDao.class);
    private final RepositorioService servicio = new RepositorioService(dao, padre);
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
        assertThrows(NoEncontradoException.class, () -> servicio.listarPorTutor(1L));
    }

    @Test void noRenombraNiDesmarcaElRepositorioPredeterminado() {
        when(dao.buscarPorId(2L)).thenReturn(Optional.of(
                new Repositorio(2L, 1L, "default", null, true, false)));

        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.actualizar(2L, new RepositorioActualizarDto("Otro", null, true)));
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.actualizar(2L, new RepositorioActualizarDto("default", null, false)));
        verify(dao, times(2)).buscarPorId(2L);
        verifyNoMoreInteractions(dao);
    }

    @Test void noBorraElRepositorioPredeterminado() {
        when(dao.buscarPorId(2L)).thenReturn(Optional.of(
                new Repositorio(2L, 1L, "default", null, true, false)));

        assertThrows(SolicitudInvalidaException.class, () -> servicio.borrar(2L));
        verify(dao).buscarPorId(2L);
        verifyNoMoreInteractions(dao);
    }

    @Test void conservaElEstadoPredeterminadoAlEditarLaDescripcion() {
        when(dao.buscarPorId(2L))
                .thenReturn(Optional.of(new Repositorio(2L, 1L, "default", null, true, false)))
                .thenReturn(Optional.of(new Repositorio(2L, 1L, "default", "Descripción", true, false)));
        when(dao.actualizar(2L, "default", "Descripción", true)).thenReturn(1);

        RepositorioRespuestaDto respuesta = servicio.actualizar(2L,
                new RepositorioActualizarDto("default", "Descripción", null));

        assertTrue(respuesta.predeterminado());
        assertEquals("Descripción", respuesta.descripcion());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a\u0000b", "final\u0000", "\uD800"})
    void rechazaTextoNoRepresentableEnNombreYDescripcion(String invalido) {
        when(padre.buscarPorId(1L)).thenReturn(Optional.of(mock(Tutor.class)));
        when(dao.buscarPorId(3L)).thenReturn(Optional.of(
                new Repositorio(3L, 1L, "Personalizado", null, false, false)));

        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.crear(1L, new RepositorioCrearDto(invalido, null, false)));
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.crear(1L, new RepositorioCrearDto("Válido", invalido, false)));
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.actualizar(3L, new RepositorioActualizarDto(invalido, null, false)));
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.actualizar(3L, new RepositorioActualizarDto("Válido", invalido, false)));
        verify(dao, times(2)).buscarPorId(3L);
        verifyNoMoreInteractions(dao);
    }

    @Test void aceptaHastaOchentaCaracteresUnicodeEnElNombre() {
        String nombre = "😀".repeat(80);
        when(padre.buscarPorId(1L)).thenReturn(Optional.of(mock(Tutor.class)));
        when(dao.insertar(any(Repositorio.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertEquals(nombre, servicio.crear(1L, new RepositorioCrearDto(nombre, null, false)).nombre());
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.crear(1L, new RepositorioCrearDto(nombre + "😀", null, false)));
        verify(dao).insertar(any(Repositorio.class));
    }

    @Test void devuelveNoEncontradoSiSeBorraElTutorDuranteElAlta() {
        when(padre.buscarPorId(1L)).thenReturn(Optional.of(mock(Tutor.class)));
        when(dao.insertar(any(Repositorio.class))).thenThrow(new DataIntegrityViolationException(
                "Clave foránea", new SQLException("Tutor inexistente", "23503")));

        assertThrows(NoEncontradoException.class,
                () -> servicio.crear(1L, new RepositorioCrearDto("Repositorio", null, false)));
    }

    @Test void noConfundeOtrosErroresDeIntegridadConUnTutorInexistente() {
        when(padre.buscarPorId(1L)).thenReturn(Optional.of(mock(Tutor.class)));
        DataIntegrityViolationException fallo = new DataIntegrityViolationException(
                "Restricción", new SQLException("Error de integridad", "23514"));
        when(dao.insertar(any(Repositorio.class))).thenThrow(fallo);

        assertSame(fallo, assertThrows(DataIntegrityViolationException.class,
                () -> servicio.crear(1L, new RepositorioCrearDto("Repositorio", null, false))));
    }
}
