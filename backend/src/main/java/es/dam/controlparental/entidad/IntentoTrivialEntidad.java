package es.dam.controlparental.entidad;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/** Intento de trivial y recompensa calculada por el backend. */
@Entity
@Table(name = "cuestionario",
        indexes = @Index(name = "idx_cuestionario_menor_fecha", columnList = "id_menor, fecha_inicio"))
@AttributeOverride(
        name = "creadoEn",
        column = @Column(name = "fecha_inicio", nullable = false, updatable = false))
public class IntentoTrivialEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cuestionario")
    private Long id;

    @Column(name = "id_menor", nullable = false)
    private Long idMenor;

    @Column(name = "fecha_fin")
    private LocalDateTime finalizadoEn;

    @Column(name = "aciertos", nullable = false)
    private Integer aciertos;

    @Column(name = "minutos_ganados", nullable = false)
    private Integer minutosGanados;

    @Column(name = "recompensa_aplicada", nullable = false)
    private boolean recompensaAplicada;

    @Column(name = "clave_idempotencia")
    private UUID claveIdempotencia;

    @Column(name = "huella_peticion", length = 64)
    private String huellaPeticion;

    protected IntentoTrivialEntidad() {
    }

    public IntentoTrivialEntidad(Long idMenor) {
        this.idMenor = idMenor;
        this.aciertos = 0;
        this.minutosGanados = 0;
        this.recompensaAplicada = false;
    }

    public Long getId() {
        return id;
    }

    public Long getIdMenor() {
        return idMenor;
    }

    public LocalDateTime getFinalizadoEn() {
        return finalizadoEn;
    }

    public Integer getAciertos() {
        return aciertos;
    }

    public void setIdMenor(Long idMenor) {
        this.idMenor = idMenor;
    }

    public Integer getMinutosGanados() {
        return minutosGanados;
    }

    public boolean isRecompensaAplicada() {
        return recompensaAplicada;
    }

    public UUID getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public String getHuellaPeticion() {
        return huellaPeticion;
    }

    public void setFinalizadoEn(LocalDateTime finalizadoEn) {
        this.finalizadoEn = finalizadoEn;
    }

    public void setAciertos(Integer aciertos) {
        this.aciertos = aciertos;
    }

    public void setMinutosGanados(Integer minutosGanados) {
        this.minutosGanados = minutosGanados;
    }

    public void setRecompensaAplicada(boolean recompensaAplicada) {
        this.recompensaAplicada = recompensaAplicada;
    }

    public void setClaveIdempotencia(UUID claveIdempotencia) {
        this.claveIdempotencia = claveIdempotencia;
    }

    public void setHuellaPeticion(String huellaPeticion) {
        this.huellaPeticion = huellaPeticion;
    }
}
