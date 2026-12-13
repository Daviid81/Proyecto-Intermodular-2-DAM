package es.dam.controlparental.controller;

import es.dam.controlparental.dto.*;
import es.dam.controlparental.service.OpcionService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class OpcionController {
    private final OpcionService servicio;
    public OpcionController(OpcionService servicio) { this.servicio = servicio; }

    @PostMapping("/api/preguntas/{idPregunta}/opciones")
    public ResponseEntity<OpcionRespuestaDto> crear(@PathVariable long idPregunta, @RequestBody OpcionCrearDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(idPregunta, datos));
    }
    @GetMapping("/api/preguntas/{idPregunta}/opciones")
    public ResponseEntity<List<OpcionRespuestaDto>> listar(@PathVariable long idPregunta) {
        return ResponseEntity.ok(servicio.listarPorPregunta(idPregunta));
    }
    @GetMapping("/api/opciones/{id}")
    public ResponseEntity<OpcionRespuestaDto> obtener(@PathVariable long id) { return ResponseEntity.ok(servicio.obtener(id)); }
    @PutMapping("/api/opciones/{id}")
    public ResponseEntity<OpcionRespuestaDto> actualizar(@PathVariable long id, @RequestBody OpcionActualizarDto datos) {
        return ResponseEntity.ok(servicio.actualizar(id, datos));
    }
    @DeleteMapping("/api/opciones/{id}")
    public ResponseEntity<Void> borrar(@PathVariable long id) {
        servicio.borrar(id);
        return ResponseEntity.noContent().build();
    }
}
