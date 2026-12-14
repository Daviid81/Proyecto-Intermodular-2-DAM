package es.dam.controlparental.controller;

import es.dam.controlparental.dto.*;
import es.dam.controlparental.service.PreguntaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class PreguntaController {
    private final PreguntaService servicio;
    public PreguntaController(PreguntaService servicio) { this.servicio = servicio; }

    @PostMapping("/api/repositorios/{idRepositorio}/preguntas")
    public ResponseEntity<PreguntaRespuestaDto> crear(@PathVariable long idRepositorio, @RequestBody PreguntaCrearDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(idRepositorio, datos));
    }
    @GetMapping("/api/repositorios/{idRepositorio}/preguntas")
    public ResponseEntity<List<PreguntaRespuestaDto>> listar(@PathVariable long idRepositorio) {
        return ResponseEntity.ok(servicio.listarPorRepositorio(idRepositorio));
    }
    @GetMapping("/api/preguntas/{id}")
    public ResponseEntity<PreguntaRespuestaDto> obtener(@PathVariable long id) { return ResponseEntity.ok(servicio.obtener(id)); }
    @PutMapping("/api/preguntas/{id}")
    public ResponseEntity<PreguntaRespuestaDto> actualizar(@PathVariable long id, @RequestBody PreguntaActualizarDto datos) {
        return ResponseEntity.ok(servicio.actualizar(id, datos));
    }
    @DeleteMapping("/api/preguntas/{id}")
    public ResponseEntity<Void> borrar(@PathVariable long id) {
        servicio.borrar(id);
        return ResponseEntity.noContent().build();
    }
}
