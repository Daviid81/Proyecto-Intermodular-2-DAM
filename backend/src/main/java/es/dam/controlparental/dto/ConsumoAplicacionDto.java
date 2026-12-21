package es.dam.controlparental.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Máximo acumulado para una aplicación y fecha UTC. */
public record ConsumoAplicacionDto(
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "^[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+$")
        String paquete,
        @NotNull LocalDate fechaUso,
        @NotNull @PositiveOrZero @Max(86_400) Long segundosAcumulados) {
}
