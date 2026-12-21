package es.dam.controlparental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Token de identidad obtenido por el tutor mediante Firebase Authentication. */
public record TutorFirebaseLoginDto(@NotBlank @Size(max = 8192) String idToken) {
}
