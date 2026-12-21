package es.dam.controlparental.dto;

/** Aplicación detectada y estado manual configurado por el tutor. */
public record AplicacionInstaladaDto(String nombre, String paquete, boolean bloqueada) {
}
