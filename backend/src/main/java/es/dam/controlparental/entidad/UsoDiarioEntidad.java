package es.dam.controlparental.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

/** Minutos acumulados por aplicación y fecha. */
@Entity
@Table(name = "registro_uso",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_registro_uso_aplicacion_fecha",
                columnNames = {"id_aplicacion", "fecha"}))
public class UsoDiarioEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_registro")
    private Long id;

    @Column(name = "id_aplicacion", nullable = false)
    private Long idAplicacion;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "minutos_usados", nullable = false)
    private Integer minutosUsados;

    @Column(name = "segundos_usados", nullable = false)
    private Long segundosUsados;

    protected UsoDiarioEntidad() {
    }

    public UsoDiarioEntidad(Long idAplicacion, LocalDate fecha, Integer minutosUsados) {
        this.idAplicacion = idAplicacion;
        this.fecha = fecha;
        this.minutosUsados = minutosUsados;
        this.segundosUsados = Math.multiplyExact(minutosUsados.longValue(), 60L);
    }

    public UsoDiarioEntidad(Long idAplicacion, LocalDate fecha, Long segundosUsados) {
        this.idAplicacion = idAplicacion;
        this.fecha = fecha;
        setSegundosUsados(segundosUsados);
    }

    public Long getId() {
        return id;
    }

    public Long getIdAplicacion() {
        return idAplicacion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Integer getMinutosUsados() {
        return minutosUsados;
    }

    public Long getSegundosUsados() {
        return segundosUsados;
    }

    public void setMinutosUsados(Integer minutosUsados) {
        this.minutosUsados = minutosUsados;
        this.segundosUsados = Math.multiplyExact(minutosUsados.longValue(), 60L);
    }

    public void setSegundosUsados(Long segundosUsados) {
        this.segundosUsados = segundosUsados;
        this.minutosUsados = Math.toIntExact(segundosUsados / 60L);
    }
}
