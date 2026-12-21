package es.dam.controlparental.controller;

import es.dam.controlparental.dto.EnviarIntentoTrivialDto;
import es.dam.controlparental.dto.PreguntaTrivialDto;
import es.dam.controlparental.dto.ResultadoIntentoTrivialDto;
import es.dam.controlparental.service.ServicioTrivial;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de trivial accesibles únicamente desde un dispositivo MENOR vinculado. */
@RestController
@RequestMapping("/api/trivial")
public class ControladorTrivial {
    private final ServicioTrivial servicio;

    public ControladorTrivial(ServicioTrivial servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/intentos")
    public ResponseEntity<List<PreguntaTrivialDto>> obtenerPreguntasSinRepeticionReciente() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicio.obtenerPreguntasSinRepeticionReciente());
    }

    @PostMapping("/respuestas")
    public ResponseEntity<ResultadoIntentoTrivialDto> registrarIntentoYCalcularRecompensa(
            @Valid @RequestBody EnviarIntentoTrivialDto solicitud) {
        return ResponseEntity.ok(servicio.registrarIntentoYCalcularRecompensa(solicitud));
    }
}
