package es.dam.controlparental.model;

import java.time.LocalDateTime;

public class Tutor {
    private Long id;
    private String usuario;
    private String email;
    private String contrasena; // hash BCrypt, nunca en claro
    private LocalDateTime fechaRegistro;

    public Tutor(Long id, String usuario, String email, String contrasena, LocalDateTime fechaRegistro) {
        this.id = id;
        this.usuario = usuario;
        this.email = email;
        this.contrasena = contrasena;
        this.fechaRegistro = fechaRegistro;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
