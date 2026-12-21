package es.dam.controlparental.entidad;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Perfil del tutor; corresponde a la tabla existente de tutores. */
@Entity
@Table(name = "tutor")
@AttributeOverride(
        name = "creadoEn",
        column = @Column(name = "fecha_registro", nullable = false, updatable = false))
public class FamiliaEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tutor")
    private Long id;

    @Column(name = "usuario", nullable = false, length = 50, unique = true)
    private String usuario;

    @Column(name = "email", nullable = false, length = 120, unique = true)
    private String email;

    @Column(name = "contrasena", nullable = false, length = 255)
    private String contrasenaHash;

    @Column(name = "firebase_uid", length = 128, unique = true)
    private String firebaseUid;

    protected FamiliaEntidad() {
    }

    public FamiliaEntidad(String usuario, String email, String contrasenaHash) {
        this.usuario = usuario;
        this.email = email;
        this.contrasenaHash = contrasenaHash;
    }

    public Long getId() {
        return id;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public void setContrasenaHash(String contrasenaHash) {
        this.contrasenaHash = contrasenaHash;
    }

    public String getFirebaseUid() {
        return firebaseUid;
    }

    public void setFirebaseUid(String firebaseUid) {
        this.firebaseUid = firebaseUid;
    }
}
