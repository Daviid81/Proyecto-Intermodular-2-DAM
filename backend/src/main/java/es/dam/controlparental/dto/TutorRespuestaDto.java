package es.dam.controlparental.dto;

import java.time.LocalDateTime;

public record TutorRespuestaDto(Long id, String usuario, String email, LocalDateTime fechaRegistro) {
}
