package es.dam.controlparental.dto;

public record ConfiguracionLimitesRespuestaDto(long idMenor, int maxGanadosSemana, int maxGanadosFinde,
                                               int numPreguntas) {
}
