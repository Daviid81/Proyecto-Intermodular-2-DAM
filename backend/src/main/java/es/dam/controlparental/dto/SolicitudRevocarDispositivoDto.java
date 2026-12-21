package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Dispositivo de la familia que el tutor desea revocar. */
public record SolicitudRevocarDispositivoDto(@NotNull @Positive Long idDispositivo) {
}
