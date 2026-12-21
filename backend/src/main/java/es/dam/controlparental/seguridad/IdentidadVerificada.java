package es.dam.controlparental.seguridad;

/** Identidad validada criptográficamente por Firebase. */
public record IdentidadVerificada(String uid, String email) {
}
