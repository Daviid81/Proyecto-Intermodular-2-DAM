package es.dam.controlparental.service;
import es.dam.controlparental.dao.*;
import es.dam.controlparental.exception.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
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
}
