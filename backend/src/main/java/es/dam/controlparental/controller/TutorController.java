package es.dam.controlparental.controller;

import es.dam.controlparental.dto.TutorActualizarDto;
import es.dam.controlparental.dto.TutorLoginDto;
import es.dam.controlparental.dto.TutorRegistroDto;
import es.dam.controlparental.dto.TutorRespuestaDto;
import es.dam.controlparental.service.TutorService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tutores")
public class TutorController {
    private final TutorService servicio;

    public TutorController(TutorService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    public ResponseEntity<TutorRespuestaDto> registrar(@RequestBody TutorRegistroDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrar(datos));
    }

    @PostMapping("/login")
    public ResponseEntity<TutorRespuestaDto> login(@RequestBody TutorLoginDto datos) {
        return ResponseEntity.ok(servicio.login(datos));
    }

    @GetMapping
    public ResponseEntity<List<TutorRespuestaDto>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutorRespuestaDto> obtener(@PathVariable long id) {
        return ResponseEntity.ok(servicio.obtener(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutorRespuestaDto> actualizar(@PathVariable long id,
                                                        @RequestBody TutorActualizarDto datos) {
        return ResponseEntity.ok(servicio.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable long id) {
        servicio.borrar(id);
        return ResponseEntity.noContent().build();
    }
}
