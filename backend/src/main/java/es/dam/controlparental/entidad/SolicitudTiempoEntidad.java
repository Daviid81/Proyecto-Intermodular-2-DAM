package es.dam.controlparental.entidad;

import es.dam.controlparental.model.EstadoSolicitudTiempo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Solicitud de tiempo iniciada desde el dispositivo del menor. */
@Entity
@Table(name = "solicitud_tiempo",
        indexes = {
                @Index(name = "idx_solicitud_familia_estado", columnList = "id_tutor, estado, creado_en"),
                @Index(name = "idx_solicitud_menor_creado", columnList = "id_menor, creado_en")
        })
public class SolicitudTiempoEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private Long id;

    @Column(name = "id_tutor", nullable = false)
    private Long idFamilia;

    @Column(name = "id_menor", nullable = false)
    private Long idMenor;

    @Column(name = "minutos_solicitados", nullable = false)
    private Integer minutosSolicitados;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoSolicitudTiempo estado;

    @Column(name = "resuelta_en")
    private LocalDateTime resueltaEn;

    protected SolicitudTiempoEntidad() {
    }

    public SolicitudTiempoEntidad(
            Long idFamilia, Long idMenor, Integer minutosSolicitados, EstadoSolicitudTiempo estado) {
        this.idFamilia = idFamilia;
        this.idMenor = idMenor;
        this.minutosSolicitados = minutosSolicitados;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Long getIdFamilia() {
        return idFamilia;
    }

    public Long getIdMenor() {
        return idMenor;
    }

    public Integer getMinutosSolicitados() {
        return minutosSolicitados;
    }

    public EstadoSolicitudTiempo getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitudTiempo estado) {
        this.estado = estado;
    }

    public LocalDateTime getResueltaEn() {
        return resueltaEn;
    }

    public void setResueltaEn(LocalDateTime resueltaEn) {
        this.resueltaEn = resueltaEn;
    }
}
