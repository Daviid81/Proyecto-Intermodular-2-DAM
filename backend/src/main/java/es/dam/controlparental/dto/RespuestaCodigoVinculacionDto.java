package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

/** Código de un solo uso; se muestra únicamente al generarlo. */
public record RespuestaCodigoVinculacionDto(
        @NotBlank @Pattern(regexp = "^[A-HJ-NP-Z2-9]{12}$") String codigo,
        @NotNull LocalDateTime expiraEn) {
}
