package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

/** Confirmación de revocación del dispositivo. */
public record RespuestaRevocarDispositivoDto(
        @NotNull @Positive Long idDispositivo,
        @NotNull LocalDateTime revocadoEn) {
}
