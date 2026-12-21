package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Minutos adicionales que solicita el dispositivo autenticado del menor. */
public record CrearSolicitudTiempoDto(
        @NotNull @Positive Integer minutosSolicitados) {
}
