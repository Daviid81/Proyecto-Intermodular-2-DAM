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
import es.dam.controlparental.dto.ConfiguracionLimitesDto;
import es.dam.controlparental.dto.ConfiguracionLimitesRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionModalidadDto;
import es.dam.controlparental.dto.ConfiguracionModalidadRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionOrigenDto;
import es.dam.controlparental.dto.ConfiguracionRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionTiempoUsoDto;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.model.Configuracion;
import es.dam.controlparental.model.Menor;
import es.dam.controlparental.model.ModoCuestionario;
import es.dam.controlparental.model.OrigenPreguntas;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConfiguracionServiceTest {
    private ConfiguracionDao configuracionDao;
    private MenorDao menorDao;
    private ConfiguracionService servicio;

    @BeforeEach
    void preparar() {
        configuracionDao = mock(ConfiguracionDao.class);
        menorDao = mock(MenorDao.class);
        servicio = new ConfiguracionService(configuracionDao, menorDao);
    }

    private void menorDeTutor(long idMenor, long idTutor) {
        when(menorDao.buscarPorId(idMenor)).thenReturn(Optional.of(new Menor(idMenor, idTutor, "Lucas", 13, null)));
    }

    private Configuracion porDefecto(long idMenor) {
        return new Configuracion(idMenor, 60, 120, 30, 60, 1, ModoCuestionario.LIBRE, 5, OrigenPreguntas.MIXTAS);
    }

    @Test
    void obtenerCreaLaFilaPorDefectoYDevuelveLosDatos() {
        menorDeTutor(5L, 1L);
        when(configuracionDao.buscarPorMenor(5L)).thenReturn(Optional.of(porDefecto(5L)));

        ConfiguracionRespuestaDto respuesta = servicio.obtener(1L, 5L);

        verify(configuracionDao).crearPorDefecto(5L);
        assertEquals(5L, respuesta.idMenor());
        assertEquals(60, respuesta.tiempoSemana());
        assertEquals(120, respuesta.tiempoFinde());
        assertEquals(30, respuesta.maxGanadosSemana());
        assertEquals(60, respuesta.maxGanadosFinde());
        assertEquals(1, respuesta.minutosAcierto());
        assertEquals(ModoCuestionario.LIBRE, respuesta.modoCuestionario());
        assertEquals(5, respuesta.numPreguntas());
        assertEquals(OrigenPreguntas.MIXTAS, respuesta.origenPreguntas());
    }

    @Test
    void obtenerMenorDeOtroTutorDaNoEncontrado() {
        menorDeTutor(5L, 2L);

        assertThrows(NoEncontradoException.class, () -> servicio.obtener(1L, 5L));
        verify(configuracionDao, never()).crearPorDefecto(any(Long.class));
    }

    @Test
    void obtenerMenorInexistenteDaNoEncontrado() {
        when(menorDao.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> servicio.obtener(1L, 99L));
        verify(configuracionDao, never()).crearPorDefecto(any(Long.class));
    }

    @Test
    void guardarTiempoNegativoSeRechaza() {
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.guardarTiempoUso(1L, 5L, new ConfiguracionTiempoUsoDto(-1, 120)));
        verify(configuracionDao, never()).actualizarTiempoUso(any(Long.class), any(Integer.class),
                any(Integer.class));
    }

    @Test
    void guardarMinutosAciertoCeroSeRechaza() {
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.guardarModalidad(1L, 5L, new ConfiguracionModalidadDto(0, ModoCuestionario.LIBRE)));
    }

    @Test
    void guardarNumPreguntasCeroSeRechaza() {
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.guardarLimites(1L, 5L, new ConfiguracionLimitesDto(30, 60, 0)));
    }

    @Test
    void guardarOrigenNuloSeRechaza() {
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.guardarOrigen(1L, 5L, new ConfiguracionOrigenDto(null)));
    }

    @Test
    void guardarLimitesCorrectoActualizaYDevuelveLosValores() {
        menorDeTutor(5L, 1L);
        when(configuracionDao.actualizarLimites(5L, 20, 40, 8)).thenReturn(1);
        Configuracion guardada = porDefecto(5L);
        guardada.setMaxGanadosSemana(20);
        guardada.setMaxGanadosFinde(40);
        guardada.setNumPreguntas(8);
        when(configuracionDao.buscarPorMenor(5L)).thenReturn(Optional.of(guardada));

        ConfiguracionLimitesRespuestaDto respuesta =
                servicio.guardarLimites(1L, 5L, new ConfiguracionLimitesDto(20, 40, 8));

        verify(configuracionDao).crearPorDefecto(5L);
        verify(configuracionDao).actualizarLimites(5L, 20, 40, 8);
        assertEquals(5L, respuesta.idMenor());
        assertEquals(20, respuesta.maxGanadosSemana());
        assertEquals(40, respuesta.maxGanadosFinde());
        assertEquals(8, respuesta.numPreguntas());
    }

    @Test
    void guardarModalidadCorrectaActualizaYDevuelveLosValores() {
        menorDeTutor(5L, 1L);
        when(configuracionDao.actualizarModalidad(5L, 3, ModoCuestionario.BLOQUE_COMPLETO)).thenReturn(1);
        Configuracion guardada = porDefecto(5L);
        guardada.setMinutosAcierto(3);
        guardada.setModoCuestionario(ModoCuestionario.BLOQUE_COMPLETO);
        when(configuracionDao.buscarPorMenor(5L)).thenReturn(Optional.of(guardada));

        ConfiguracionModalidadRespuestaDto respuesta =
                servicio.guardarModalidad(1L, 5L, new ConfiguracionModalidadDto(3, ModoCuestionario.BLOQUE_COMPLETO));

        verify(configuracionDao).actualizarModalidad(5L, 3, ModoCuestionario.BLOQUE_COMPLETO);
        assertEquals(3, respuesta.minutosAcierto());
        assertEquals(ModoCuestionario.BLOQUE_COMPLETO, respuesta.modoCuestionario());
    }
}
