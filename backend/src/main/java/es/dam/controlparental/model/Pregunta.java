package es.dam.controlparental.model;

import java.time.LocalDateTime;
public class Pregunta {
    private Long id;
    private Long idRepositorio;
    private Long idTutor;
    private String tipo;
    private String enunciado;
    private String justificacion;
    private Integer edadObjetivo;
    private LocalDateTime fechaCreacion;

    public Pregunta(Long id, Long idRepositorio, Long idTutor, String tipo, String enunciado, String justificacion, Integer edadObjetivo, LocalDateTime fechaCreacion) {
        this.id = id;
        this.idRepositorio = idRepositorio;
        this.idTutor = idTutor;
        this.tipo = tipo;
        this.enunciado = enunciado;
        this.justificacion = justificacion;
        this.edadObjetivo = edadObjetivo;
        this.fechaCreacion = fechaCreacion;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIdRepositorio() { return idRepositorio; }
    public void setIdRepositorio(Long idRepositorio) { this.idRepositorio = idRepositorio; }
    public Long getIdTutor() { return idTutor; }
    public void setIdTutor(Long idTutor) { this.idTutor = idTutor; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }
    public String getJustificacion() { return justificacion; }
    public void setJustificacion(String justificacion) { this.justificacion = justificacion; }
    public Integer getEdadObjetivo() { return edadObjetivo; }
    public void setEdadObjetivo(Integer edadObjetivo) { this.edadObjetivo = edadObjetivo; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
