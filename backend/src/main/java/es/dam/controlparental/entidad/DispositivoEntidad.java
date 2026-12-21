package es.dam.controlparental.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/** Dispositivo del menor, vinculado a su perfil y a la familia responsable. */
@Entity
@Table(name = "dispositivo",
        indexes = {
                @Index(name = "idx_dispositivo_familia", columnList = "id_tutor, id_dispositivo")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_dispositivo_menor", columnNames = "id_menor")
        })
public class DispositivoEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dispositivo")
    private Long id;

    @Column(name = "id_tutor", nullable = false)
    private Long idFamilia;

    @Column(name = "id_menor", nullable = false)
    private Long idMenor;

    @Column(name = "identificador", nullable = false, length = 100, unique = true)
    private String identificador;

    @Column(name = "token_hash", length = 64, unique = true)
    private String tokenHash;

    @Column(name = "token_expira_en")
    private LocalDateTime tokenExpiraEn;

    @Column(name = "revocado_en")
    private LocalDateTime revocadoEn;

    protected DispositivoEntidad() {
    }

    public DispositivoEntidad(Long idFamilia, Long idMenor, String identificador) {
        this.idFamilia = idFamilia;
        this.idMenor = idMenor;
        this.identificador = identificador;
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

    public String getIdentificador() {
        return identificador;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public LocalDateTime getTokenExpiraEn() {
        return tokenExpiraEn;
    }

    public LocalDateTime getRevocadoEn() {
        return revocadoEn;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public void setTokenExpiraEn(LocalDateTime tokenExpiraEn) {
        this.tokenExpiraEn = tokenExpiraEn;
    }

    public void setRevocadoEn(LocalDateTime revocadoEn) {
        this.revocadoEn = revocadoEn;
    }
}
