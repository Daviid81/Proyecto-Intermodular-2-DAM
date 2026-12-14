package es.dam.controlparental.controller;

import es.dam.controlparental.dto.ConfiguracionLimitesDto;
import es.dam.controlparental.dto.ConfiguracionLimitesRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionModalidadDto;
import es.dam.controlparental.dto.ConfiguracionModalidadRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionOrigenDto;
import es.dam.controlparental.dto.ConfiguracionOrigenRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionTiempoUsoDto;
import es.dam.controlparental.dto.ConfiguracionTiempoUsoRespuestaDto;
import es.dam.controlparental.service.ConfiguracionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tutores/{idTutor}/menores/{idMenor}/configuracion")
public class ConfiguracionController {
    private final ConfiguracionService servicio;

    public ConfiguracionController(ConfiguracionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("")
    public ResponseEntity<ConfiguracionRespuestaDto> obtener(@PathVariable("idTutor") long idTutor,
                                                             @PathVariable("idMenor") long idMenor) {
        return ResponseEntity.ok(servicio.obtener(idTutor, idMenor));
    }

    @GetMapping("/tiempo-uso")
    public ResponseEntity<ConfiguracionTiempoUsoRespuestaDto> obtenerTiempoUso(
            @PathVariable("idTutor") long idTutor, @PathVariable("idMenor") long idMenor) {
        return ResponseEntity.ok(servicio.obtenerTiempoUso(idTutor, idMenor));
    }

    @PutMapping("/tiempo-uso")
    public ResponseEntity<ConfiguracionTiempoUsoRespuestaDto> guardarTiempoUso(
            @PathVariable("idTutor") long idTutor, @PathVariable("idMenor") long idMenor,
            @RequestBody ConfiguracionTiempoUsoDto datos) {
        return ResponseEntity.ok(servicio.guardarTiempoUso(idTutor, idMenor, datos));
    }

    @GetMapping("/origen-preguntas")
    public ResponseEntity<ConfiguracionOrigenRespuestaDto> obtenerOrigen(
            @PathVariable("idTutor") long idTutor, @PathVariable("idMenor") long idMenor) {
        return ResponseEntity.ok(servicio.obtenerOrigen(idTutor, idMenor));
    }

    @PutMapping("/origen-preguntas")
    public ResponseEntity<ConfiguracionOrigenRespuestaDto> guardarOrigen(
            @PathVariable("idTutor") long idTutor, @PathVariable("idMenor") long idMenor,
            @RequestBody ConfiguracionOrigenDto datos) {
        return ResponseEntity.ok(servicio.guardarOrigen(idTutor, idMenor, datos));
    }

    @GetMapping("/modalidad-cuestionario")
    public ResponseEntity<ConfiguracionModalidadRespuestaDto> obtenerModalidad(
            @PathVariable("idTutor") long idTutor, @PathVariable("idMenor") long idMenor) {
        return ResponseEntity.ok(servicio.obtenerModalidad(idTutor, idMenor));
    }

    @PutMapping("/modalidad-cuestionario")
    public ResponseEntity<ConfiguracionModalidadRespuestaDto> guardarModalidad(
            @PathVariable("idTutor") long idTutor, @PathVariable("idMenor") long idMenor,
            @RequestBody ConfiguracionModalidadDto datos) {
        return ResponseEntity.ok(servicio.guardarModalidad(idTutor, idMenor, datos));
    }

    @GetMapping("/limites")
    public ResponseEntity<ConfiguracionLimitesRespuestaDto> obtenerLimites(
            @PathVariable("idTutor") long idTutor, @PathVariable("idMenor") long idMenor) {
        return ResponseEntity.ok(servicio.obtenerLimites(idTutor, idMenor));
    }

    @PutMapping("/limites")
    public ResponseEntity<ConfiguracionLimitesRespuestaDto> guardarLimites(
            @PathVariable("idTutor") long idTutor, @PathVariable("idMenor") long idMenor,
            @RequestBody ConfiguracionLimitesDto datos) {
        return ResponseEntity.ok(servicio.guardarLimites(idTutor, idMenor, datos));
    }
}
