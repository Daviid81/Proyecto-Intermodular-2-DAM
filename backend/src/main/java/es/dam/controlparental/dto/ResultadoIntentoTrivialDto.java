package es.dam.controlparental.dto;

import java.time.LocalDateTime;

/** Resultado calculado por el backend para un intento, incluido su enfriamiento si falló. */
public record ResultadoIntentoTrivialDto(
        Long idCuestionario,
        int aciertos,
        int preguntasTotales,
        boolean superoUmbral,
        int minutosOtorgados,
        LocalDateTime enfriamientoHasta,
        boolean repetido) {
}
