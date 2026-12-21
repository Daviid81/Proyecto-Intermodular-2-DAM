package es.dam.controlparental.evento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Registra en el log las resoluciones confirmadas por la transacción. */
@Component
public class AuditorSolicitudTiempo {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuditorSolicitudTiempo.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void registrar(EventoSolicitudTiempoResuelta evento) {
        LOGGER.info(
                "Solicitud de tiempo {} resuelta por familia {}: estado={}, minutosAnadidos={}, resueltaEn={}",
                evento.idSolicitud(),
                evento.idFamiliaResolutora(),
                evento.estado(),
                evento.minutosAnadidos(),
                evento.resueltaEn());
    }
}
