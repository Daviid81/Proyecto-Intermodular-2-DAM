package es.dam.controlparental.dto;

import es.dam.controlparental.model.EstadoBloqueo;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Resultado de aceptar o reconocer una repetición de telemetría. */
public record ResultadoInstantaneaUsoDto(
        UUID claveIdempotencia,
        boolean repetida,
        LocalDate fechaEvaluadaUtc,
        long segundosUsadosHoy,
        long limiteEfectivoSegundos,
        EstadoBloqueo estado,
        List<EstadoAplicacionDto> aplicaciones) {
}
