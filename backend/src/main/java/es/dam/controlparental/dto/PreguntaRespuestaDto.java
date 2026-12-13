package es.dam.controlparental.dto;

import java.time.LocalDateTime;
public record PreguntaRespuestaDto(Long id, Long idRepositorio, Long idTutor, String tipo, String enunciado, String justificacion, Integer edadObjetivo, LocalDateTime fechaCreacion) {}
