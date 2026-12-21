package es.dam.controlparental.evento;

import es.dam.controlparental.model.EstadoSolicitudTiempo;
import java.time.LocalDateTime;

/** Evento emitido al resolver una solicitud, con actor, instante y minutos concedidos. */
public record EventoSolicitudTiempoResuelta(
        Long idSolicitud,
        Long idFamiliaResolutora,
        Long idMenor,
        EstadoSolicitudTiempo estado,
        Integer minutosAnadidos,
        LocalDateTime resueltaEn) {
}
