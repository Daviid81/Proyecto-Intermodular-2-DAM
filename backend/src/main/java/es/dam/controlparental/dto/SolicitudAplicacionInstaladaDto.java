package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de inventario que puede enviar el dispositivo del menor. */
public record SolicitudAplicacionInstaladaDto(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "^[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+$")
        String paquete) {
}
