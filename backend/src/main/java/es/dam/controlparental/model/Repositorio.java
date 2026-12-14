package es.dam.controlparental.model;

public class Repositorio {
    private Long id;
    private Long idTutor;
    private String nombre;
    private String descripcion;
    private boolean predeterminado;
    private boolean esIa;

    public Repositorio(Long id, Long idTutor, String nombre, String descripcion, boolean predeterminado, boolean esIa) {
        this.id = id;
        this.idTutor = idTutor;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.predeterminado = predeterminado;
        this.esIa = esIa;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIdTutor() { return idTutor; }
    public void setIdTutor(Long idTutor) { this.idTutor = idTutor; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean getPredeterminado() { return predeterminado; }
    public void setPredeterminado(boolean predeterminado) { this.predeterminado = predeterminado; }
    public boolean getEsIa() { return esIa; }
    public void setEsIa(boolean esIa) { this.esIa = esIa; }
}
