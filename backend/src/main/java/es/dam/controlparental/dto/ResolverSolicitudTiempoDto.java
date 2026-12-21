package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Versión que el tutor espera resolver, para detectar decisiones obsoletas. */
public record ResolverSolicitudTiempoDto(
        @NotNull @PositiveOrZero Long versionEsperada) {
}
