package es.dam.controlparental.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

/** Cambios parciales que solo puede aplicar el tutor a la política del menor. */
public record ParchePoliticaDto(
        @NotNull @PositiveOrZero Long versionEsperada,
        @PositiveOrZero @Max(86_400) Long limiteDiarioLaborableSegundos,
        @PositiveOrZero @Max(86_400) Long limiteDiarioFinDeSemanaSegundos,
        @PositiveOrZero @Max(86_400) Long bonificacionManualSegundos,
        @PositiveOrZero @Max(86_400) Long maximoBonificacionTrivialDiariaSegundos,
        @PositiveOrZero @Max(10_080) Integer maxMinutosGanadosSemana,
        @PositiveOrZero @Max(10_080) Integer maxMinutosGanadosFinDeSemana,
        @Min(1) @Max(1_440) Integer minutosPorAcierto,
        @Pattern(regexp = "LIBRE|BLOQUE_COMPLETO") String modoCuestionario,
        @Min(1) @Max(100) Integer numeroPreguntas,
        @Pattern(regexp = "IA|PROPIAS|MIXTAS") String origenPreguntas,
        Boolean triviaActivada) {

    public boolean sinCambios() {
        return limiteDiarioLaborableSegundos == null
                && limiteDiarioFinDeSemanaSegundos == null
                && bonificacionManualSegundos == null
                && maximoBonificacionTrivialDiariaSegundos == null
                && maxMinutosGanadosSemana == null
                && maxMinutosGanadosFinDeSemana == null
                && minutosPorAcierto == null
                && modoCuestionario == null
                && numeroPreguntas == null
                && origenPreguntas == null
                && triviaActivada == null;
    }
}
