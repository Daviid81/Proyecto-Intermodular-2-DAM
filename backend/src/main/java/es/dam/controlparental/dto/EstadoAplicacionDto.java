package es.dam.controlparental.dto;

import es.dam.controlparental.model.EstadoBloqueo;

/** Estado efectivo de una aplicación tras aplicar la política diaria. */
public record EstadoAplicacionDto(
        String nombre,
        String paquete,
        EstadoBloqueo estado) {
}
