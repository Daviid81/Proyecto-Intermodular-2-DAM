package es.dam.controlparental.dto;

import java.time.Instant;
import java.util.UUID;

/** Estructura común de error con identificador de trazabilidad. */
public record ErrorApiDto(
        Instant fecha,
        int status,
        String codigo,
        String mensaje,
        String ruta,
        String idTrazabilidad) {

    public static ErrorApiDto crear(
            int status, String codigo, String mensaje, String ruta) {
        return new ErrorApiDto(
                Instant.now(),
                status,
                codigo,
                mensaje,
                ruta,
                UUID.randomUUID().toString());
    }
}
