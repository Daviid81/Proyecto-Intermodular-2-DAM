package es.dam.controlparental.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Inventario sincronizado por el dispositivo autenticado. */
public record SolicitudRegistrarAplicacionesDto(
        @NotEmpty @Size(max = 500) List<@Valid SolicitudAplicacionInstaladaDto> aplicaciones) {
}
