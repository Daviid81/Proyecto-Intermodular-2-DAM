package es.dam.controlparental.controller;

import es.dam.controlparental.dto.MenorActualizarDto;
import es.dam.controlparental.dto.MenorCrearDto;
import es.dam.controlparental.dto.MenorRespuestaDto;
import es.dam.controlparental.service.MenorService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MenorController {
    private final MenorService servicio;

    public MenorController(MenorService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/api/tutores/{idTutor}/menores")
    public ResponseEntity<MenorRespuestaDto> crear(@PathVariable long idTutor, @RequestBody MenorCrearDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(idTutor, datos));
    }

    @GetMapping("/api/tutores/{idTutor}/menores")
    public ResponseEntity<List<MenorRespuestaDto>> listarPorTutor(@PathVariable long idTutor) {
        return ResponseEntity.ok(servicio.listarPorTutor(idTutor));
    }

    @GetMapping("/api/menores/{id}")
    public ResponseEntity<MenorRespuestaDto> obtener(@PathVariable long id) {
        return ResponseEntity.ok(servicio.obtener(id));
    }

    @PutMapping("/api/menores/{id}")
    public ResponseEntity<MenorRespuestaDto> actualizar(@PathVariable long id,
                                                        @RequestBody MenorActualizarDto datos) {
        return ResponseEntity.ok(servicio.actualizar(id, datos));
    }

    @DeleteMapping("/api/menores/{id}")
    public ResponseEntity<Void> borrar(@PathVariable long id) {
        servicio.borrar(id);
        return ResponseEntity.noContent().build();
    }
}
