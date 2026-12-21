package es.dam.controlparental.dto;

import java.util.List;

/** Pregunta y opciones públicas; nunca incluye cuál opción es la correcta. */
public record PreguntaTrivialDto(
        Long idCuestionario,
        Long idPregunta,
        String enunciado,
        List<OpcionTrivialDto> opciones) {

    public record OpcionTrivialDto(Long id, String texto) {
    }
}
