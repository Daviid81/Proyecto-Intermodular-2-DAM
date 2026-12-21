package es.dam.controlparental.controller;

import es.dam.controlparental.dto.RespuestaCodigoVinculacionDto;
import es.dam.controlparental.dto.RespuestaRevocarDispositivoDto;
import es.dam.controlparental.dto.RespuestaVinculacionDispositivoDto;
import es.dam.controlparental.dto.SolicitudGenerarCodigoVinculacionDto;
import es.dam.controlparental.dto.SolicitudReclamarVinculacionDto;
import es.dam.controlparental.dto.SolicitudRevocarDispositivoDto;
import es.dam.controlparental.service.ServicioVinculacion;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints para emitir, reclamar y revocar vinculaciones de dispositivos. */
@RestController
@RequestMapping("/api/vinculaciones")
public class VinculacionController {
    private final ServicioVinculacion servicio;

    public VinculacionController(ServicioVinculacion servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/codigos")
    public ResponseEntity<RespuestaCodigoVinculacionDto> generarCodigo(
            @Valid @RequestBody SolicitudGenerarCodigoVinculacionDto solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicio.generarCodigoUnSoloUso(solicitud.idMenor()));
    }

    @PostMapping("/reclamar")
    public ResponseEntity<RespuestaVinculacionDispositivoDto> reclamarCodigo(
            @Valid @RequestBody SolicitudReclamarVinculacionDto solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicio.reclamarCodigoVinculacion(
                        solicitud.codigo(), solicitud.identificadorDispositivo()));
    }

    @PostMapping("/revocaciones")
    public ResponseEntity<RespuestaRevocarDispositivoDto> revocarDispositivo(
            @Valid @RequestBody SolicitudRevocarDispositivoDto solicitud) {
        return ResponseEntity.ok(servicio.revocarDispositivo(solicitud.idDispositivo()));
    }
}
