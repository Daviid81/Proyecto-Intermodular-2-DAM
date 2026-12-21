package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Código y huella estable del dispositivo que solicita la vinculación. */
public record SolicitudReclamarVinculacionDto(
        @NotBlank @Pattern(regexp = "^[A-HJ-NP-Z2-9]{12}$") String codigo,
        @NotBlank @Size(max = 100) @Pattern(regexp = "^[A-Za-z0-9._:-]+$") String identificadorDispositivo) {
}
