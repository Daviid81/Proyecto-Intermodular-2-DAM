package es.dam.controlparental.model;

public class Configuracion {
    private long idMenor;
    private int tiempoSemana;
    private int tiempoFinde;
    private int maxGanadosSemana;
    private int maxGanadosFinde;
    private int minutosAcierto;
    private ModoCuestionario modoCuestionario;
    private int numPreguntas;
    private OrigenPreguntas origenPreguntas;

    public Configuracion(long idMenor, int tiempoSemana, int tiempoFinde, int maxGanadosSemana,
                         int maxGanadosFinde, int minutosAcierto, ModoCuestionario modoCuestionario,
                         int numPreguntas, OrigenPreguntas origenPreguntas) {
        this.idMenor = idMenor;
        this.tiempoSemana = tiempoSemana;
        this.tiempoFinde = tiempoFinde;
        this.maxGanadosSemana = maxGanadosSemana;
        this.maxGanadosFinde = maxGanadosFinde;
        this.minutosAcierto = minutosAcierto;
        this.modoCuestionario = modoCuestionario;
        this.numPreguntas = numPreguntas;
        this.origenPreguntas = origenPreguntas;
    }

    public long getIdMenor() { return idMenor; }
    public void setIdMenor(long idMenor) { this.idMenor = idMenor; }

    public int getTiempoSemana() { return tiempoSemana; }
    public void setTiempoSemana(int tiempoSemana) { this.tiempoSemana = tiempoSemana; }

    public int getTiempoFinde() { return tiempoFinde; }
    public void setTiempoFinde(int tiempoFinde) { this.tiempoFinde = tiempoFinde; }

    public int getMaxGanadosSemana() { return maxGanadosSemana; }
    public void setMaxGanadosSemana(int maxGanadosSemana) { this.maxGanadosSemana = maxGanadosSemana; }

    public int getMaxGanadosFinde() { return maxGanadosFinde; }
    public void setMaxGanadosFinde(int maxGanadosFinde) { this.maxGanadosFinde = maxGanadosFinde; }

    public int getMinutosAcierto() { return minutosAcierto; }
    public void setMinutosAcierto(int minutosAcierto) { this.minutosAcierto = minutosAcierto; }

    public ModoCuestionario getModoCuestionario() { return modoCuestionario; }
    public void setModoCuestionario(ModoCuestionario modoCuestionario) { this.modoCuestionario = modoCuestionario; }

    public int getNumPreguntas() { return numPreguntas; }
    public void setNumPreguntas(int numPreguntas) { this.numPreguntas = numPreguntas; }

    public OrigenPreguntas getOrigenPreguntas() { return origenPreguntas; }
    public void setOrigenPreguntas(OrigenPreguntas origenPreguntas) { this.origenPreguntas = origenPreguntas; }
}
