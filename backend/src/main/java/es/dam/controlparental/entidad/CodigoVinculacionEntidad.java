package es.dam.controlparental.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/** Código de un solo uso emitido por el tutor para un perfil de menor. */
@Entity
@Table(name = "codigo_vinculacion",
        uniqueConstraints = @UniqueConstraint(name = "uq_codigo_hash", columnNames = "codigo_hash"))
public class CodigoVinculacionEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_codigo")
    private Long id;

    @Column(name = "id_tutor", nullable = false)
    private Long idFamilia;

    @Column(name = "id_menor", nullable = false)
    private Long idMenor;

    @Column(name = "codigo_hash", nullable = false, length = 128)
    private String codigoHash;

    @Column(name = "expira_en", nullable = false)
    private LocalDateTime expiraEn;

    @Column(name = "usado_en")
    private LocalDateTime usadoEn;

    protected CodigoVinculacionEntidad() {
    }

    public CodigoVinculacionEntidad(
            Long idFamilia, Long idMenor, String codigoHash, LocalDateTime expiraEn) {
        this.idFamilia = idFamilia;
        this.idMenor = idMenor;
        this.codigoHash = codigoHash;
        this.expiraEn = expiraEn;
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

    public String getCodigoHash() {
        return codigoHash;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }

    public LocalDateTime getUsadoEn() {
        return usadoEn;
    }

    public void setUsadoEn(LocalDateTime usadoEn) {
        this.usadoEn = usadoEn;
    }
}
