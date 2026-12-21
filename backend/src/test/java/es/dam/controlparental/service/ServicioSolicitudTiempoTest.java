package es.dam.controlparental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.dam.controlparental.dto.CrearSolicitudTiempoDto;
import es.dam.controlparental.dto.ResolverSolicitudTiempoDto;
import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import es.dam.controlparental.entidad.SolicitudTiempoEntidad;
import es.dam.controlparental.evento.EventoSolicitudTiempoResuelta;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.model.EstadoBloqueo;
import es.dam.controlparental.model.EstadoSolicitudTiempo;
import es.dam.controlparental.model.RolUsuario;
import es.dam.controlparental.repositorio.PoliticaDispositivoRepositorio;
import es.dam.controlparental.repositorio.SolicitudTiempoRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import es.dam.controlparental.seguridad.PrincipalSeguridadFamilia;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.context.ApplicationEventPublisher;

class ServicioSolicitudTiempoTest {
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 21, 12, 0);

    @Test
    void soloPermiteCrearCuandoElMenorEstaBloqueadoYNoTieneOtraPendiente() {
        Dependencias dependencias = new Dependencias();
        when(dependencias.telemetria.consultarEstadoBloqueoActual())
                .thenReturn(EstadoBloqueo.BLOQUEADO);
        when(dependencias.politicas.bloquearDeFamilia(7L, 12L))
                .thenReturn(Optional.of(mock(PoliticaDispositivoEntidad.class)));
        when(dependencias.solicitudes.countByIdFamiliaAndIdMenorAndEstado(
                7L, 12L, EstadoSolicitudTiempo.PENDIENTE))
                .thenReturn(0L);
        when(dependencias.solicitudes.saveAndFlush(any(SolicitudTiempoEntidad.class)))
                .thenAnswer(invocacion -> {
                    SolicitudTiempoEntidad solicitud = invocacion.getArgument(0);
                    ReflectionTestUtils.setField(solicitud, "id", 41L);
                    ReflectionTestUtils.setField(solicitud, "version", 0L);
                    ReflectionTestUtils.setField(solicitud, "creadoEn", AHORA);
                    return solicitud;
                });

        var respuesta = dependencias.servicio().crearSolicitud(new CrearSolicitudTiempoDto(15));

        assertEquals(EstadoSolicitudTiempo.PENDIENTE, respuesta.estado());
        assertEquals(15, respuesta.minutosSolicitados());
        assertEquals(AHORA.plusMinutes(30), respuesta.expiraEn());
        verify(dependencias.solicitudes).saveAndFlush(any(SolicitudTiempoEntidad.class));
    }

    @Test
    void aprobacionRegistraTutorInstanteYMinutosConcedidos() {
        Dependencias dependencias = new Dependencias();
        SolicitudTiempoEntidad solicitud = solicitudPendiente(41L, 2L, AHORA.minusMinutes(1));
        when(dependencias.contexto.exigirTutor()).thenReturn(7L);
        when(dependencias.solicitudes.findByIdAndIdFamilia(41L, 7L))
                .thenReturn(Optional.of(solicitud));
        when(dependencias.solicitudes.bloquearPorIdYFamilia(41L, 7L))
                .thenReturn(Optional.of(solicitud));
        when(dependencias.politicas.bloquearDeFamilia(7L, 12L))
                .thenReturn(Optional.of(mock(PoliticaDispositivoEntidad.class)));
        when(dependencias.solicitudes.saveAndFlush(solicitud)).thenReturn(solicitud);

        var respuesta = dependencias.servicio().aprobarSolicitud(
                41L, new ResolverSolicitudTiempoDto(2L));

        assertEquals(EstadoSolicitudTiempo.APROBADA, respuesta.estado());
        assertEquals(15, respuesta.minutosAnadidos());
        assertEquals(7L, respuesta.resueltaPorFamilia());
        assertEquals(AHORA, respuesta.resueltaEn());
        verify(dependencias.eventos).publishEvent(any(EventoSolicitudTiempoResuelta.class));
    }

    @Test
    void solicitudVencidaNoSeApruebaNiEmiteEventoDeConcesion() {
        Dependencias dependencias = new Dependencias();
        SolicitudTiempoEntidad solicitud = solicitudPendiente(41L, 2L, AHORA.minusMinutes(31));
        when(dependencias.contexto.exigirTutor()).thenReturn(7L);
        when(dependencias.solicitudes.findByIdAndIdFamilia(41L, 7L))
                .thenReturn(Optional.of(solicitud));
        when(dependencias.solicitudes.bloquearPorIdYFamilia(41L, 7L))
                .thenReturn(Optional.of(solicitud));
        when(dependencias.politicas.bloquearDeFamilia(7L, 12L))
                .thenReturn(Optional.of(mock(PoliticaDispositivoEntidad.class)));
        when(dependencias.solicitudes.saveAndFlush(solicitud)).thenReturn(solicitud);

        var respuesta = dependencias.servicio().aprobarSolicitud(
                41L, new ResolverSolicitudTiempoDto(2L));

        assertEquals(EstadoSolicitudTiempo.EXPIRADA, respuesta.estado());
        assertEquals(0, respuesta.minutosAnadidos());
        verify(dependencias.eventos, never()).publishEvent(any(EventoSolicitudTiempoResuelta.class));
    }

    @Test
    void versionDesactualizadaNoCambiaLaSolicitud() {
        Dependencias dependencias = new Dependencias();
        SolicitudTiempoEntidad solicitud = solicitudPendiente(41L, 2L, AHORA.minusMinutes(1));
        when(dependencias.contexto.exigirTutor()).thenReturn(7L);
        when(dependencias.solicitudes.findByIdAndIdFamilia(41L, 7L))
                .thenReturn(Optional.of(solicitud));
        when(dependencias.solicitudes.bloquearPorIdYFamilia(41L, 7L))
                .thenReturn(Optional.of(solicitud));
        when(dependencias.politicas.bloquearDeFamilia(7L, 12L))
                .thenReturn(Optional.of(mock(PoliticaDispositivoEntidad.class)));

        assertThrows(ConflictoException.class, () -> dependencias.servicio()
                .aprobarSolicitud(41L, new ResolverSolicitudTiempoDto(1L)));
        assertEquals(EstadoSolicitudTiempo.PENDIENTE, solicitud.getEstado());
        verify(dependencias.solicitudes, never()).saveAndFlush(solicitud);
    }

    private SolicitudTiempoEntidad solicitudPendiente(
            Long id, Long version, LocalDateTime creadoEn) {
        SolicitudTiempoEntidad solicitud = new SolicitudTiempoEntidad(
                7L, 12L, 15, EstadoSolicitudTiempo.PENDIENTE);
        ReflectionTestUtils.setField(solicitud, "id", id);
        ReflectionTestUtils.setField(solicitud, "version", version);
        ReflectionTestUtils.setField(solicitud, "creadoEn", creadoEn);
        return solicitud;
    }

    private static final class Dependencias {
        final SolicitudTiempoRepositorio solicitudes = mock(SolicitudTiempoRepositorio.class);
        final PoliticaDispositivoRepositorio politicas = mock(PoliticaDispositivoRepositorio.class);
        final ServicioTelemetria telemetria = mock(ServicioTelemetria.class);
        final ContextoSeguridadFamilia contexto = mock(ContextoSeguridadFamilia.class);
        final ApplicationEventPublisher eventos = mock(ApplicationEventPublisher.class);
        final ProveedorReloj reloj = () -> AHORA;

        Dependencias() {
            when(contexto.exigirMenor()).thenReturn(
                    new PrincipalSeguridadFamilia(RolUsuario.MENOR, 7L, 12L, 31L, "menor"));
        }

        ServicioSolicitudTiempo servicio() {
            return new ServicioSolicitudTiempo(
                    solicitudes, politicas, telemetria, contexto, reloj, eventos);
        }
    }
}
