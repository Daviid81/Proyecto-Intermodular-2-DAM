package es.dam.controlparental.service;

import es.dam.controlparental.dto.CrearSolicitudTiempoDto;
import es.dam.controlparental.dto.SolicitudTiempoRespuestaDto;
import es.dam.controlparental.dto.ResolverSolicitudTiempoDto;
import es.dam.controlparental.entidad.SolicitudTiempoEntidad;
import es.dam.controlparental.evento.EventoSolicitudTiempoResuelta;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.model.EstadoBloqueo;
import es.dam.controlparental.model.EstadoSolicitudTiempo;
import es.dam.controlparental.repositorio.PoliticaDispositivoRepositorio;
import es.dam.controlparental.repositorio.SolicitudTiempoRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import es.dam.controlparental.seguridad.PrincipalSeguridadFamilia;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Controla solicitudes de minutos con transiciones atómicas y ámbito de familia. */
@Service
public class ServicioSolicitudTiempo {
    private static final long CADUCIDAD_MINUTOS = 30;

    private final SolicitudTiempoRepositorio solicitudes;
    private final PoliticaDispositivoRepositorio politicas;
    private final ServicioTelemetria telemetria;
    private final ContextoSeguridadFamilia contexto;
    private final ProveedorReloj reloj;
    private final ApplicationEventPublisher eventos;

    public ServicioSolicitudTiempo(
            SolicitudTiempoRepositorio solicitudes,
            PoliticaDispositivoRepositorio politicas,
            ServicioTelemetria telemetria,
            ContextoSeguridadFamilia contexto,
            ProveedorReloj reloj,
            ApplicationEventPublisher eventos) {
        this.solicitudes = solicitudes;
        this.politicas = politicas;
        this.telemetria = telemetria;
        this.contexto = contexto;
        this.reloj = reloj;
        this.eventos = eventos;
    }

    @Transactional
    public SolicitudTiempoRespuestaDto crearSolicitud(CrearSolicitudTiempoDto datos) {
        PrincipalSeguridadFamilia menor = contexto.exigirMenor();
        if (datos == null || datos.minutosSolicitados() == null
                || datos.minutosSolicitados() <= 0) {
            throw new SolicitudInvalidaException("Los minutos solicitados deben ser positivos");
        }

        exigirPoliticaBloqueada(menor.familiaId(), menor.menorId());
        LocalDateTime ahora = reloj.ahora();
        expirarAntesDe(ahora);
        if (telemetria.consultarEstadoBloqueoActual() != EstadoBloqueo.BLOQUEADO) {
            throw new ConflictoException("Solo se puede solicitar tiempo cuando el límite está agotado");
        }
        if (solicitudes.countByIdFamiliaAndIdMenorAndEstado(
                menor.familiaId(), menor.menorId(), EstadoSolicitudTiempo.PENDIENTE) > 0) {
            throw new ConflictoException("Ya existe una solicitud pendiente para este menor");
        }

        SolicitudTiempoEntidad solicitud = new SolicitudTiempoEntidad(
                menor.familiaId(),
                menor.menorId(),
                datos.minutosSolicitados(),
                EstadoSolicitudTiempo.PENDIENTE);
        return aRespuesta(solicitudes.saveAndFlush(solicitud));
    }

    @Transactional
    public List<SolicitudTiempoRespuestaDto> listarPendientesPorFamilia() {
        Long idFamilia = contexto.exigirTutor();
        expirarAntesDe(reloj.ahora());
        return solicitudes.findByIdFamiliaAndEstadoOrderByCreadoEnDesc(
                        idFamilia, EstadoSolicitudTiempo.PENDIENTE)
                .stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional
    public List<SolicitudTiempoRespuestaDto> listarSolicitudesPropias() {
        PrincipalSeguridadFamilia menor = contexto.exigirMenor();
        expirarAntesDe(reloj.ahora());
        return solicitudes.findByIdFamiliaAndIdMenorOrderByCreadoEnDesc(
                        menor.familiaId(), menor.menorId())
                .stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional
    public SolicitudTiempoRespuestaDto consultarEstado(Long idSolicitud) {
        PrincipalSeguridadFamilia menor = contexto.exigirMenor();
        expirarAntesDe(reloj.ahora());
        SolicitudTiempoEntidad solicitud = solicitudes
                .findByIdAndIdFamilia(idSolicitud, menor.familiaId())
                .filter(actual -> actual.getIdMenor().equals(menor.menorId()))
                .orElseThrow(() -> new NoEncontradoException("Solicitud de tiempo no encontrada"));
        return aRespuesta(solicitud);
    }

    @Transactional
    public SolicitudTiempoRespuestaDto aprobarSolicitud(
            Long idSolicitud, ResolverSolicitudTiempoDto resolucion) {
        return resolver(idSolicitud, resolucion, EstadoSolicitudTiempo.APROBADA);
    }

    @Transactional
    public SolicitudTiempoRespuestaDto rechazarSolicitud(
            Long idSolicitud, ResolverSolicitudTiempoDto resolucion) {
        return resolver(idSolicitud, resolucion, EstadoSolicitudTiempo.RECHAZADA);
    }

    @Transactional
    public int expirarSolicitudesVencidas() {
        return expirarAntesDe(reloj.ahora());
    }

    private SolicitudTiempoRespuestaDto resolver(
            Long idSolicitud,
            ResolverSolicitudTiempoDto resolucion,
            EstadoSolicitudTiempo nuevoEstado) {
        if (resolucion == null || resolucion.versionEsperada() == null
                || idSolicitud == null || idSolicitud <= 0) {
            throw new SolicitudInvalidaException("Se requiere la solicitud y su versionEsperada");
        }
        Long idFamilia = contexto.exigirTutor();
        SolicitudTiempoEntidad referencia = solicitudes
                .findByIdAndIdFamilia(idSolicitud, idFamilia)
                .orElseThrow(() -> new NoEncontradoException("Solicitud de tiempo no encontrada"));
        exigirPoliticaBloqueada(idFamilia, referencia.getIdMenor());
        SolicitudTiempoEntidad solicitud = solicitudes
                .bloquearPorIdYFamilia(idSolicitud, idFamilia)
                .orElseThrow(() -> new NoEncontradoException("Solicitud de tiempo no encontrada"));

        if (!resolucion.versionEsperada().equals(solicitud.getVersion())) {
            throw new ConflictoException("La solicitud cambió; consulta su estado actual");
        }
        if (solicitud.getEstado() != EstadoSolicitudTiempo.PENDIENTE) {
            throw new ConflictoException("La solicitud ya fue resuelta");
        }

        LocalDateTime ahora = reloj.ahora();
        if (!solicitud.getCreadoEn().plusMinutes(CADUCIDAD_MINUTOS).isAfter(ahora)) {
            solicitud.setEstado(EstadoSolicitudTiempo.EXPIRADA);
            solicitud.setResueltaEn(ahora);
            return aRespuesta(solicitudes.saveAndFlush(solicitud));
        }

        solicitud.setEstado(nuevoEstado);
        solicitud.setResueltaEn(ahora);
        SolicitudTiempoEntidad resuelta = solicitudes.saveAndFlush(solicitud);
        int minutosAnadidos = nuevoEstado == EstadoSolicitudTiempo.APROBADA
                ? solicitud.getMinutosSolicitados()
                : 0;
        eventos.publishEvent(new EventoSolicitudTiempoResuelta(
                resuelta.getId(),
                idFamilia,
                resuelta.getIdMenor(),
                nuevoEstado,
                minutosAnadidos,
                ahora));
        return aRespuesta(resuelta);
    }

    private void exigirPoliticaBloqueada(Long idFamilia, Long idMenor) {
        politicas.bloquearDeFamilia(idFamilia, idMenor)
                .orElseThrow(() -> new NoEncontradoException("Política del menor no encontrada"));
    }

    private int expirarAntesDe(LocalDateTime ahora) {
        return solicitudes.expirarPendientesVencidas(
                ahora.minusMinutes(CADUCIDAD_MINUTOS), ahora);
    }

    private SolicitudTiempoRespuestaDto aRespuesta(SolicitudTiempoEntidad solicitud) {
        EstadoSolicitudTiempo estado = solicitud.getEstado();
        Integer minutosAnadidos = estado == EstadoSolicitudTiempo.APROBADA
                ? solicitud.getMinutosSolicitados()
                : 0;
        Long resueltaPorFamilia = estado == EstadoSolicitudTiempo.APROBADA
                        || estado == EstadoSolicitudTiempo.RECHAZADA
                ? solicitud.getIdFamilia()
                : null;
        LocalDateTime creadoEn = solicitud.getCreadoEn();
        return new SolicitudTiempoRespuestaDto(
                solicitud.getId(),
                solicitud.getIdMenor(),
                solicitud.getMinutosSolicitados(),
                minutosAnadidos,
                estado,
                creadoEn,
                creadoEn.plusMinutes(CADUCIDAD_MINUTOS),
                solicitud.getResueltaEn(),
                resueltaPorFamilia,
                solicitud.getVersion());
    }
}
