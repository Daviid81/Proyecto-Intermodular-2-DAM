package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Perfil menor seleccionado por el tutor para emitir un código. */
public record SolicitudGenerarCodigoVinculacionDto(@NotNull @Positive Long idMenor) {
}
