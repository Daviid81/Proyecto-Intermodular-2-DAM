package es.dam.controlparental.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Instantánea repetible con contadores acumulados, no incrementales. */
public record InstantaneaUsoDto(
        @NotNull UUID claveIdempotencia,
        @NotNull Instant marcaTemporal,
        @NotEmpty @Size(max = 2_000) List<@Valid ConsumoAplicacionDto> consumos) {
}
