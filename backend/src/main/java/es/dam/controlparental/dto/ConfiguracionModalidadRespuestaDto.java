package es.dam.controlparental.dto;

import es.dam.controlparental.model.ModoCuestionario;

public record ConfiguracionModalidadRespuestaDto(long idMenor, int minutosAcierto,
                                                 ModoCuestionario modoCuestionario) {
}
