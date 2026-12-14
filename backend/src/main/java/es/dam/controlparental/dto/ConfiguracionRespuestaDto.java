package es.dam.controlparental.dto;

import es.dam.controlparental.model.ModoCuestionario;
import es.dam.controlparental.model.OrigenPreguntas;

public record ConfiguracionRespuestaDto(long idMenor, int tiempoSemana, int tiempoFinde, int maxGanadosSemana,
                                        int maxGanadosFinde, int minutosAcierto,
                                        ModoCuestionario modoCuestionario, int numPreguntas,
                                        OrigenPreguntas origenPreguntas) {
}
