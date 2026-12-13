package es.dam.controlparental.model;

public class Opcion {
    private Long id;
    private Long idPregunta;
    private String texto;
    private boolean esCorrecta;

    public Opcion(Long id, Long idPregunta, String texto, boolean esCorrecta) {
        this.id = id;
        this.idPregunta = idPregunta;
        this.texto = texto;
        this.esCorrecta = esCorrecta;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIdPregunta() { return idPregunta; }
    public void setIdPregunta(Long idPregunta) { this.idPregunta = idPregunta; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public boolean getEsCorrecta() { return esCorrecta; }
    public void setEsCorrecta(boolean esCorrecta) { this.esCorrecta = esCorrecta; }
}
