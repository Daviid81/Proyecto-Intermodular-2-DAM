package es.dam.controlparental.dto;

import es.dam.controlparental.model.EstadoSolicitudTiempo;
import java.time.LocalDateTime;

/** Estado visible y datos de auditoría de una solicitud de tiempo. */
public record SolicitudTiempoRespuestaDto(
        Long id,
        Long idMenor,
        Integer minutosSolicitados,
        Integer minutosAnadidos,
        EstadoSolicitudTiempo estado,
        LocalDateTime creadoEn,
        LocalDateTime expiraEn,
        LocalDateTime resueltaEn,
        Long resueltaPorFamilia,
        Long version) {
}
