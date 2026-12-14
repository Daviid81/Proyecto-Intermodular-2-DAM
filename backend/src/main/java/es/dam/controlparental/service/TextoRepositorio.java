package es.dam.controlparental.service;

import es.dam.controlparental.exception.SolicitudInvalidaException;

final class TextoRepositorio {
    private TextoRepositorio() {}

    static String obligatorio(String valor, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new SolicitudInvalidaException("El texto es obligatorio");
        }
        String limpio = compatibleConPostgres(valor).trim();
        if (maximo > 0 && limpio.codePointCount(0, limpio.length()) > maximo) {
            throw new SolicitudInvalidaException("Texto demasiado largo");
        }
        return limpio;
    }

    static String compatibleConPostgres(String valor) {
        if (valor != null && valor.codePoints().anyMatch(
                punto -> punto == 0 || (punto >= Character.MIN_SURROGATE && punto <= Character.MAX_SURROGATE))) {
            throw new SolicitudInvalidaException("El texto contiene caracteres no válidos");
        }
        return valor;
    }
}
