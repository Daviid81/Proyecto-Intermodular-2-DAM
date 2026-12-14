package es.dam.controlparental.controller;

import es.dam.controlparental.dto.*;
import es.dam.controlparental.service.RepositorioService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class RepositorioController {
    private final RepositorioService servicio;
    public RepositorioController(RepositorioService servicio) { this.servicio = servicio; }

    @PostMapping("/api/tutores/{idTutor}/repositorios")
    public ResponseEntity<RepositorioRespuestaDto> crear(@PathVariable long idTutor, @RequestBody RepositorioCrearDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(idTutor, datos));
    }
    @GetMapping("/api/tutores/{idTutor}/repositorios")
    public ResponseEntity<List<RepositorioRespuestaDto>> listar(@PathVariable long idTutor) {
        return ResponseEntity.ok(servicio.listarPorTutor(idTutor));
    }
    @GetMapping("/api/repositorios/{id}")
    public ResponseEntity<RepositorioRespuestaDto> obtener(@PathVariable long id) { return ResponseEntity.ok(servicio.obtener(id)); }
    @PutMapping("/api/repositorios/{id}")
    public ResponseEntity<RepositorioRespuestaDto> actualizar(@PathVariable long id, @RequestBody RepositorioActualizarDto datos) {
        return ResponseEntity.ok(servicio.actualizar(id, datos));
    }
    @DeleteMapping("/api/repositorios/{id}")
    public ResponseEntity<Void> borrar(@PathVariable long id) {
        servicio.borrar(id);
        return ResponseEntity.noContent().build();
    }
}
