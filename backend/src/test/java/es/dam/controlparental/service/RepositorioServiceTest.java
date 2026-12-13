package es.dam.controlparental.service;
import es.dam.controlparental.dao.*;
import es.dam.controlparental.exception.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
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
}
