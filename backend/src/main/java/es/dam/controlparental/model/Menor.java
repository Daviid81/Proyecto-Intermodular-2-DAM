package es.dam.controlparental.model;

public class Menor {
    private Long id;
    private Long idTutor;
    private String nombre;
    private int edad;
    private String idDispositivo; // puede ser null hasta que se vincula el móvil

    public Menor(Long id, Long idTutor, String nombre, int edad, String idDispositivo) {
        this.id = id;
        this.idTutor = idTutor;
        this.nombre = nombre;
        this.edad = edad;
        this.idDispositivo = idDispositivo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdTutor() { return idTutor; }
    public void setIdTutor(Long idTutor) { this.idTutor = idTutor; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public String getIdDispositivo() { return idDispositivo; }
    public void setIdDispositivo(String idDispositivo) { this.idDispositivo = idDispositivo; }
}
