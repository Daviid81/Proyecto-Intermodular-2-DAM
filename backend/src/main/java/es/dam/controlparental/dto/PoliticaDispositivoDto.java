package es.dam.controlparental.dto;

/** Política consultable por el tutor y versión necesaria para evitar actualizaciones perdidas. */
public record PoliticaDispositivoDto(
        Long idMenor,
        Long version,
        Long limiteDiarioLaborableSegundos,
        Long limiteDiarioFinDeSemanaSegundos,
        Long bonificacionManualSegundos,
        Long maximoBonificacionTrivialDiariaSegundos,
        Integer maxMinutosGanadosSemana,
        Integer maxMinutosGanadosFinDeSemana,
        Integer minutosPorAcierto,
        String modoCuestionario,
        Integer numeroPreguntas,
        String origenPreguntas,
        boolean triviaActivada) {
}
