package es.dam.controlparental.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.dam.controlparental.dto.ParchePoliticaDto;
import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.mapeador.MapeadorPoliticaDispositivo;
import es.dam.controlparental.repositorio.PoliticaDispositivoRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ServicioPoliticaTest {
    @Test
    void tutorPuedeActivarTriviaMedianteElParcheDePolitica() {
        PoliticaDispositivoRepositorio politicas = mock(PoliticaDispositivoRepositorio.class);
        ContextoSeguridadFamilia contexto = mock(ContextoSeguridadFamilia.class);
        MapeadorPoliticaDispositivo mapeador = mock(MapeadorPoliticaDispositivo.class);
        PoliticaDispositivoEntidad politica = mock(PoliticaDispositivoEntidad.class);
        when(contexto.exigirTutor()).thenReturn(7L);
        when(politicas.bloquearDeFamilia(7L, 12L)).thenReturn(Optional.of(politica));
        when(politica.getVersion()).thenReturn(5L);
        when(politicas.saveAndFlush(politica)).thenReturn(politica);

        ServicioPolitica servicio = new ServicioPolitica(politicas, contexto, mapeador);
        ParchePoliticaDto parche = new ParchePoliticaDto(
                5L, null, null, null, null, null, null, null, null, null, null, true);

        servicio.actualizarPoliticaParcial(12L, parche);

        verify(politica).setTriviaActivada(true);
        verify(politicas).saveAndFlush(politica);
    }

    @Test
    void versionObsoletaNoSobrescribePolitica() {
        PoliticaDispositivoRepositorio politicas = mock(PoliticaDispositivoRepositorio.class);
        ContextoSeguridadFamilia contexto = mock(ContextoSeguridadFamilia.class);
        MapeadorPoliticaDispositivo mapeador = mock(MapeadorPoliticaDispositivo.class);
        PoliticaDispositivoEntidad politica = mock(PoliticaDispositivoEntidad.class);
        when(contexto.exigirTutor()).thenReturn(7L);
        when(politicas.bloquearDeFamilia(7L, 12L)).thenReturn(Optional.of(politica));
        when(politica.getVersion()).thenReturn(5L);

        ServicioPolitica servicio = new ServicioPolitica(politicas, contexto, mapeador);
        ParchePoliticaDto parche = new ParchePoliticaDto(
                4L, 3_600L, null, null, null, null, null, null, null, null, null, null);

        assertThrows(ConflictoException.class,
                () -> servicio.actualizarPoliticaParcial(12L, parche));
        verify(politicas, never()).saveAndFlush(politica);
        verify(politica, never()).setLimiteDiarioLaborableSegundos(3_600L);
    }
}
