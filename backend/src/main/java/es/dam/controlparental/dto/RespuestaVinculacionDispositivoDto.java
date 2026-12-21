package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

/** Credencial opaca mostrada una sola vez tras reclamar un código válido. */
public record RespuestaVinculacionDispositivoDto(
        @NotNull @Positive Long idDispositivo,
        @NotNull @Positive Long idMenor,
        @NotBlank String tokenDispositivo,
        @NotNull LocalDateTime tokenExpiraEn) {
}
