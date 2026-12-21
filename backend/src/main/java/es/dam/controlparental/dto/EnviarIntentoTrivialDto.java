package es.dam.controlparental.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/** Respuestas elegidas por el menor; aciertos y recompensa los calcula el servidor. */
public record EnviarIntentoTrivialDto(
        @NotNull @Positive Long idCuestionario,
        @NotNull UUID claveIdempotencia,
        @NotEmpty @Size(max = 100) List<@Valid RespuestaTrivialDto> respuestas) {

    public record RespuestaTrivialDto(
            @NotNull @Positive Long idPregunta,
            @NotNull @Positive Long idOpcion) {
    }
}
