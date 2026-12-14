package es.dam.controlparental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.dam.controlparental.dao.ConfiguracionDao;
import es.dam.controlparental.dao.MenorDao;
import es.dam.controlparental.dao.TutorDao;
import es.dam.controlparental.dto.MenorActualizarDto;
import es.dam.controlparental.dto.MenorCrearDto;
import es.dam.controlparental.dto.MenorRespuestaDto;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.model.Menor;
import es.dam.controlparental.model.Tutor;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MenorServiceTest {
    private MenorDao menorDao;
    private TutorDao tutorDao;
    private ConfiguracionDao configuracionDao;
    private MenorService servicio;

    @BeforeEach
    void preparar() {
        menorDao = mock(MenorDao.class);
        tutorDao = mock(TutorDao.class);
        configuracionDao = mock(ConfiguracionDao.class);
        servicio = new MenorService(menorDao, tutorDao, configuracionDao);
    }

    private void tutorExiste(long id) {
        when(tutorDao.buscarPorId(id))
                .thenReturn(Optional.of(new Tutor(id, "ana", "ana@correo.es", "hash", LocalDateTime.now())));
    }

    @Test
    void crearMenorCorrectoDevuelveElMenorConSuTutor() {
        tutorExiste(1L);
        when(menorDao.insertar(any(Menor.class))).thenAnswer(inv -> {
            Menor m = inv.getArgument(0);
            m.setId(10L);
            return m;
        });

        MenorRespuestaDto respuesta = servicio.crear(1L, new MenorCrearDto("  Lucas ", 13));

        assertEquals(10L, respuesta.id());
        assertEquals(1L, respuesta.idTutor());
        assertEquals("Lucas", respuesta.nombre());
        assertEquals(13, respuesta.edad());
    }

    @Test
    void crearMenorCreaSuConfiguracionPorDefecto() {
        tutorExiste(1L);
        when(menorDao.insertar(any(Menor.class))).thenAnswer(inv -> {
            Menor m = inv.getArgument(0);
            m.setId(10L);
            return m;
        });

        servicio.crear(1L, new MenorCrearDto("Lucas", 13));

        verify(configuracionDao).crearPorDefecto(10L);
    }

    @Test
    void crearConEdad11SeRechaza() {
        assertThrows(SolicitudInvalidaException.class, () -> servicio.crear(1L, new MenorCrearDto("Lucas", 11)));
        verify(menorDao, never()).insertar(any());
    }

    @Test
    void crearConEdad17SeRechaza() {
        assertThrows(SolicitudInvalidaException.class, () -> servicio.crear(1L, new MenorCrearDto("Lucas", 17)));
        verify(menorDao, never()).insertar(any());
    }

    @Test
    void crearSinEdadSeRechaza() {
        assertThrows(SolicitudInvalidaException.class, () -> servicio.crear(1L, new MenorCrearDto("Lucas", null)));
        verify(menorDao, never()).insertar(any());
    }

    @Test
    void crearConNombreRepetidoEnElMismoTutorDaConflicto() {
        tutorExiste(1L);
        when(menorDao.existeNombreEnTutor(1L, "Lucas")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.crear(1L, new MenorCrearDto("Lucas", 14)));
        verify(menorDao, never()).insertar(any());
    }

    @Test
    void crearConTutorInexistenteDaNoEncontrado() {
        when(tutorDao.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> servicio.crear(99L, new MenorCrearDto("Lucas", 14)));
        verify(menorDao, never()).insertar(any());
    }

    @Test
    void actualizarConDispositivoDeOtroMenorDaConflicto() {
        when(menorDao.buscarPorId(5L)).thenReturn(Optional.of(new Menor(5L, 1L, "Lucas", 14, null)));
        when(menorDao.existeDispositivoDeOtro("movil-1", 5L)).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> servicio.actualizar(5L, new MenorActualizarDto("Lucas", 14, "movil-1")));
        verify(menorDao, never()).actualizar(any(Long.class), any(), any(Integer.class), any());
    }

    @Test
    void borrarInexistenteDaNoEncontrado() {
        when(menorDao.borrar(99L)).thenReturn(0);

        assertThrows(NoEncontradoException.class, () -> servicio.borrar(99L));
    }
}
