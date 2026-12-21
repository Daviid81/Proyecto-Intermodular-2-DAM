package es.dam.controlparental.controller;

import es.dam.controlparental.dto.CrearSolicitudTiempoDto;
import es.dam.controlparental.dto.ResolverSolicitudTiempoDto;
import es.dam.controlparental.dto.SolicitudTiempoRespuestaDto;
import es.dam.controlparental.service.ServicioSolicitudTiempo;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de solicitudes de minutos con autorización por rol y familia. */
@RestController
@RequestMapping("/api/solicitudes-tiempo")
public class ControladorSolicitudTiempo {
    private final ServicioSolicitudTiempo servicio;

    public ControladorSolicitudTiempo(ServicioSolicitudTiempo servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    public ResponseEntity<SolicitudTiempoRespuestaDto> crearSolicitud(
            @Valid @RequestBody CrearSolicitudTiempoDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearSolicitud(datos));
    }

    @GetMapping("/mias")
    public ResponseEntity<List<SolicitudTiempoRespuestaDto>> listarSolicitudesPropias() {
        return ResponseEntity.ok(servicio.listarSolicitudesPropias());
    }

    @GetMapping("/mias/{idSolicitud}")
    public ResponseEntity<SolicitudTiempoRespuestaDto> consultarEstado(
            @PathVariable Long idSolicitud) {
        return ResponseEntity.ok(servicio.consultarEstado(idSolicitud));
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<SolicitudTiempoRespuestaDto>> listarPendientesPorFamilia() {
        return ResponseEntity.ok(servicio.listarPendientesPorFamilia());
    }

    @PostMapping("/{idSolicitud}/aprobar")
    public ResponseEntity<SolicitudTiempoRespuestaDto> aprobarSolicitud(
            @PathVariable Long idSolicitud,
            @Valid @RequestBody ResolverSolicitudTiempoDto resolucion) {
        return ResponseEntity.ok(servicio.aprobarSolicitud(idSolicitud, resolucion));
    }

    @PostMapping("/{idSolicitud}/rechazar")
    public ResponseEntity<SolicitudTiempoRespuestaDto> rechazarSolicitud(
            @PathVariable Long idSolicitud,
            @Valid @RequestBody ResolverSolicitudTiempoDto resolucion) {
        return ResponseEntity.ok(servicio.rechazarSolicitud(idSolicitud, resolucion));
    }
}
