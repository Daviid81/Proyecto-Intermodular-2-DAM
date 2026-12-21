package es.dam.controlparental.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Aplicación detectada en el dispositivo de un menor. */
@Entity
@Table(name = "aplicacion",
        indexes = @Index(name = "idx_aplicacion_menor", columnList = "id_menor"),
        uniqueConstraints = @UniqueConstraint(
                name = "uq_aplicacion_menor_paquete",
                columnNames = {"id_menor", "paquete"}))
public class AplicacionInstaladaEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aplicacion")
    private Long id;

    @Column(name = "id_menor", nullable = false)
    private Long idMenor;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "paquete", nullable = false, length = 255)
    private String paquete;

    @Column(name = "bloqueada", nullable = false)
    private boolean bloqueada;

    protected AplicacionInstaladaEntidad() {
    }

    public AplicacionInstaladaEntidad(Long idMenor, String nombre, String paquete) {
        this.idMenor = idMenor;
        this.nombre = nombre;
        this.paquete = paquete;
    }

    public Long getId() {
        return id;
    }

    public Long getIdMenor() {
        return idMenor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPaquete() {
        return paquete;
    }

    public boolean isBloqueada() {
        return bloqueada;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPaquete(String paquete) {
        this.paquete = paquete;
    }

    public void setBloqueada(boolean bloqueada) {
        this.bloqueada = bloqueada;
    }
}
