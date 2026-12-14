package es.dam.controlparental.dto;

import es.dam.controlparental.model.ModoCuestionario;

public record ConfiguracionModalidadDto(Integer minutosAcierto, ModoCuestionario modoCuestionario) {
}
