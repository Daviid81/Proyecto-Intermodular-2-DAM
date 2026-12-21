package es.dam.controlparental.controller;

import es.dam.controlparental.dto.AplicacionInstaladaDto;
import es.dam.controlparental.dto.InstantaneaUsoDto;
import es.dam.controlparental.dto.ResultadoInstantaneaUsoDto;
import es.dam.controlparental.dto.SolicitudRegistrarAplicacionesDto;
import es.dam.controlparental.service.ServicioTelemetria;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints autenticados por credencial de dispositivo para telemetría del menor. */
@RestController
@RequestMapping("/api/telemetria")
public class ControladorTelemetria {
    private final ServicioTelemetria servicio;

    public ControladorTelemetria(ServicioTelemetria servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/aplicaciones")
    public ResponseEntity<List<AplicacionInstaladaDto>> registrarAplicacionesInstaladas(
            @Valid @RequestBody SolicitudRegistrarAplicacionesDto solicitud) {
        return ResponseEntity.ok(servicio.registrarAplicacionesInstaladas(solicitud));
    }

    @PostMapping("/instantaneas")
    public ResponseEntity<ResultadoInstantaneaUsoDto> sincronizarInstantaneaUso(
            @Valid @RequestBody InstantaneaUsoDto instantanea) {
        return ResponseEntity.ok(servicio.sincronizarInstantaneaUso(instantanea));
    }
}
