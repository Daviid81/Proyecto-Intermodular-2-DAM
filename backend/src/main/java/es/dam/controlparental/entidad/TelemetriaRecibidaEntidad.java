package es.dam.controlparental.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/** Recibo persistente para deduplicar instantáneas de cada dispositivo. */
@Entity
@Table(name = "telemetria_recibida")
public class TelemetriaRecibidaEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_telemetria")
    private Long id;

    @Column(name = "id_dispositivo", nullable = false)
    private Long idDispositivo;

    @Column(name = "clave_idempotencia", nullable = false)
    private UUID claveIdempotencia;

    @Column(name = "marca_temporal", nullable = false)
    private LocalDateTime marcaTemporal;

    @Column(name = "huella_contenido", nullable = false, length = 64)
    private String huellaContenido;

    protected TelemetriaRecibidaEntidad() {
    }

    public TelemetriaRecibidaEntidad(
            Long idDispositivo, UUID claveIdempotencia,
            LocalDateTime marcaTemporal, String huellaContenido) {
        this.idDispositivo = idDispositivo;
        this.claveIdempotencia = claveIdempotencia;
        this.marcaTemporal = marcaTemporal;
        this.huellaContenido = huellaContenido;
    }

    public Long getId() {
        return id;
    }

    public Long getIdDispositivo() {
        return idDispositivo;
    }

    public UUID getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public LocalDateTime getMarcaTemporal() {
        return marcaTemporal;
    }

    public String getHuellaContenido() {
        return huellaContenido;
    }
}
