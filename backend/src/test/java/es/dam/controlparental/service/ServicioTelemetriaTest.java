package es.dam.controlparental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.dam.controlparental.dto.ConsumoAplicacionDto;
import es.dam.controlparental.dto.InstantaneaUsoDto;
import es.dam.controlparental.entidad.AplicacionInstaladaEntidad;
import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import es.dam.controlparental.entidad.TelemetriaRecibidaEntidad;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.mapeador.MapeadorAplicacionInstalada;
import es.dam.controlparental.model.EstadoBloqueo;
import es.dam.controlparental.model.RolUsuario;
import es.dam.controlparental.repositorio.AplicacionInstaladaRepositorio;
import es.dam.controlparental.repositorio.IntentoTrivialRepositorio;
import es.dam.controlparental.repositorio.PoliticaDispositivoRepositorio;
import es.dam.controlparental.repositorio.SolicitudTiempoRepositorio;
import es.dam.controlparental.repositorio.TelemetriaRecibidaRepositorio;
import es.dam.controlparental.repositorio.UsoDiarioRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import es.dam.controlparental.seguridad.PrincipalSeguridadFamilia;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ServicioTelemetriaTest {
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 2, 1, 10, 0);

    @Test
    void claveReutilizadaConContenidoDistintoSeRechazaSinActualizarUso() {
        Dependencias dependencias = new Dependencias();
        UUID clave = UUID.randomUUID();
        InstantaneaUsoDto instantanea = instantanea(clave, 1_200L);
        when(dependencias.recibidas.findByIdDispositivoAndClaveIdempotencia(31L, clave))
                .thenReturn(Optional.of(new TelemetriaRecibidaEntidad(
                        31L, clave, AHORA, "0".repeat(64))));

        assertThrows(ConflictoException.class,
                () -> dependencias.servicio().sincronizarInstantaneaUso(instantanea));
        verify(dependencias.usos, never())
                .registrarMaximoSegundosAcumulados(any(), any(), any());
    }

    @Test
    void marcaTemporalConMasDeCincoMinutosDeFuturoSeRechaza() {
        Dependencias dependencias = new Dependencias();
        InstantaneaUsoDto instantanea = new InstantaneaUsoDto(
                UUID.randomUUID(),
                AHORA.plusMinutes(6).toInstant(ZoneOffset.UTC),
                List.of(new ConsumoAplicacionDto(
                        "com.ejemplo.correo", AHORA.toLocalDate(), 60L)));

        assertThrows(SolicitudInvalidaException.class,
                () -> dependencias.servicio().sincronizarInstantaneaUso(instantanea));
        verify(dependencias.recibidas, never())
                .insertarSiNoExiste(any(), any(), any(), any());
    }

    @Test
    void instantaneaAcumuladaSePersisteYDevuelveEstadoActual() {
        Dependencias dependencias = new Dependencias();
        UUID clave = UUID.randomUUID();
        InstantaneaUsoDto instantanea = instantanea(clave, 3_600L);
        AplicacionInstaladaEntidad aplicacion = mock(AplicacionInstaladaEntidad.class);
        when(aplicacion.getId()).thenReturn(98L);
        when(aplicacion.getNombre()).thenReturn("Correo");
        when(aplicacion.getPaquete()).thenReturn("com.ejemplo.correo");
        PoliticaDispositivoEntidad politica = new PoliticaDispositivoEntidad(12L);
        politica.setLimiteDiarioLaborableSegundos(7_200L);
        politica.setLimiteDiarioFinDeSemanaSegundos(7_200L);
        politica.setBonificacionManualSegundos(0L);
        politica.setMaximoBonificacionTrivialDiariaSegundos(0L);
        when(dependencias.recibidas.insertarSiNoExiste(
                eq(31L), eq(clave), any(LocalDateTime.class), any(String.class)))
                .thenReturn(1);
        when(dependencias.aplicaciones.findByIdMenorAndPaquete(12L, "com.ejemplo.correo"))
                .thenReturn(Optional.of(aplicacion));
        when(dependencias.aplicaciones.findByIdMenorOrderByPaqueteAsc(12L))
                .thenReturn(List.of(aplicacion));
        when(dependencias.politicas.bloquearDeFamilia(7L, 12L))
                .thenReturn(Optional.of(politica));
        when(dependencias.usos.sumarSegundosDelDia(12L, AHORA.toLocalDate()))
                .thenReturn(3_600L);
        when(dependencias.intentos.sumarMinutosGanadosDelDiaDeFamilia(
                eq(7L), eq(12L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(dependencias.solicitudes.sumarMinutosAprobadosDelDiaDeFamilia(
                eq(7L), eq(12L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(15L);

        var resultado = dependencias.servicio().sincronizarInstantaneaUso(instantanea);

        verify(dependencias.usos).registrarMaximoSegundosAcumulados(
                aplicacion.getId(), AHORA.toLocalDate(), 3_600L);
        assertFalse(resultado.repetida());
        assertEquals(3_600L, resultado.segundosUsadosHoy());
        assertEquals(8_100L, resultado.limiteEfectivoSegundos());
        assertEquals(EstadoBloqueo.ACTIVO, resultado.estado());
        assertEquals(EstadoBloqueo.ACTIVO, resultado.aplicaciones().getFirst().estado());
    }

    private InstantaneaUsoDto instantanea(UUID clave, long segundos) {
        return new InstantaneaUsoDto(
                clave,
                AHORA.toInstant(ZoneOffset.UTC),
                List.of(new ConsumoAplicacionDto(
                        "com.ejemplo.correo", AHORA.toLocalDate(), segundos)));
    }

    private static final class Dependencias {
        final AplicacionInstaladaRepositorio aplicaciones =
                mock(AplicacionInstaladaRepositorio.class);
        final UsoDiarioRepositorio usos = mock(UsoDiarioRepositorio.class);
        final TelemetriaRecibidaRepositorio recibidas =
                mock(TelemetriaRecibidaRepositorio.class);
        final PoliticaDispositivoRepositorio politicas =
                mock(PoliticaDispositivoRepositorio.class);
        final IntentoTrivialRepositorio intentos = mock(IntentoTrivialRepositorio.class);
        final SolicitudTiempoRepositorio solicitudes = mock(SolicitudTiempoRepositorio.class);
        final ContextoSeguridadFamilia contexto = mock(ContextoSeguridadFamilia.class);
        final ProveedorReloj reloj = () -> AHORA;

        Dependencias() {
            when(contexto.exigirMenor()).thenReturn(
                    new PrincipalSeguridadFamilia(RolUsuario.MENOR, 7L, 12L, 31L, "menor"));
        }

        ServicioTelemetria servicio() {
            return new ServicioTelemetria(
                    aplicaciones,
                    usos,
                    recibidas,
                    politicas,
                    intentos,
                    solicitudes,
                    contexto,
                    reloj,
                    new MapeadorAplicacionInstalada());
        }
    }
}
