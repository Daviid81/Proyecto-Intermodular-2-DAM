package es.dam.controlparental.controller;

import es.dam.controlparental.dto.ParchePoliticaDto;
import es.dam.controlparental.dto.PoliticaDispositivoDto;
import es.dam.controlparental.service.ServicioPolitica;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Consulta y modifica políticas dentro de la familia autenticada. */
@RestController
@RequestMapping("/api/politicas")
public class ControladorPolitica {
    private final ServicioPolitica servicio;

    public ControladorPolitica(ServicioPolitica servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{idMenor}")
    public ResponseEntity<PoliticaDispositivoDto> consultarPolitica(
            @PathVariable Long idMenor) {
        return ResponseEntity.ok(servicio.consultarPolitica(idMenor));
    }

    @PatchMapping("/{idMenor}")
    public ResponseEntity<PoliticaDispositivoDto> actualizarPoliticaParcial(
            @PathVariable Long idMenor,
            @Valid @RequestBody ParchePoliticaDto parche) {
        return ResponseEntity.ok(servicio.actualizarPoliticaParcial(idMenor, parche));
    }
}
