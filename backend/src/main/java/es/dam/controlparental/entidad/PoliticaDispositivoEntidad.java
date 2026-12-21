package es.dam.controlparental.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Configuración parental asociada a un perfil de menor. */
@Entity
@Table(name = "configuracion")
public class PoliticaDispositivoEntidad extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_config")
    private Long id;

    @Column(name = "id_menor", nullable = false, unique = true)
    private Long idMenor;

    @Column(name = "tiempo_semana", nullable = false)
    private Integer minutosSemana;

    @Column(name = "tiempo_finde", nullable = false)
    private Integer minutosFinDeSemana;

    @Column(name = "max_ganados_semana", nullable = false)
    private Integer maxMinutosGanadosSemana;

    @Column(name = "max_ganados_finde", nullable = false)
    private Integer maxMinutosGanadosFinDeSemana;

    @Column(name = "minutos_acierto", nullable = false)
    private Integer minutosPorAcierto;

    @Column(name = "modo_cuestionario", nullable = false, length = 15)
    private String modoCuestionario;

    @Column(name = "num_preguntas", nullable = false)
    private Integer numeroPreguntas;

    @Column(name = "origen_preguntas", nullable = false, length = 10)
    private String origenPreguntas;

    @Column(name = "limite_diario_laborable_segundos", nullable = false)
    private Long limiteDiarioLaborableSegundos;

    @Column(name = "limite_diario_fin_de_semana_segundos", nullable = false)
    private Long limiteDiarioFinDeSemanaSegundos;

    @Column(name = "bonificacion_manual_segundos", nullable = false)
    private Long bonificacionManualSegundos;

    @Column(name = "maximo_bonificacion_trivial_diaria_segundos", nullable = false)
    private Long maximoBonificacionTrivialDiariaSegundos;

    @Column(name = "trivia_activada", nullable = false)
    private boolean triviaActivada;

    protected PoliticaDispositivoEntidad() {
    }

    public PoliticaDispositivoEntidad(Long idMenor) {
        this.idMenor = idMenor;
    }

    public Long getId() {
        return id;
    }

    public Long getIdMenor() {
        return idMenor;
    }

    public void setIdMenor(Long idMenor) {
        this.idMenor = idMenor;
    }

    public Integer getMinutosSemana() {
        return minutosSemana;
    }

    public void setMinutosSemana(Integer minutosSemana) {
        this.minutosSemana = minutosSemana;
    }

    public Integer getMinutosFinDeSemana() {
        return minutosFinDeSemana;
    }

    public void setMinutosFinDeSemana(Integer minutosFinDeSemana) {
        this.minutosFinDeSemana = minutosFinDeSemana;
    }

    public Integer getMaxMinutosGanadosSemana() {
        return maxMinutosGanadosSemana;
    }

    public void setMaxMinutosGanadosSemana(Integer maxMinutosGanadosSemana) {
        this.maxMinutosGanadosSemana = maxMinutosGanadosSemana;
    }

    public Integer getMaxMinutosGanadosFinDeSemana() {
        return maxMinutosGanadosFinDeSemana;
    }

    public void setMaxMinutosGanadosFinDeSemana(Integer maxMinutosGanadosFinDeSemana) {
        this.maxMinutosGanadosFinDeSemana = maxMinutosGanadosFinDeSemana;
    }

    public Integer getMinutosPorAcierto() {
        return minutosPorAcierto;
    }

    public void setMinutosPorAcierto(Integer minutosPorAcierto) {
        this.minutosPorAcierto = minutosPorAcierto;
    }

    public String getModoCuestionario() {
        return modoCuestionario;
    }

    public void setModoCuestionario(String modoCuestionario) {
        this.modoCuestionario = modoCuestionario;
    }

    public Integer getNumeroPreguntas() {
        return numeroPreguntas;
    }

    public void setNumeroPreguntas(Integer numeroPreguntas) {
        this.numeroPreguntas = numeroPreguntas;
    }

    public String getOrigenPreguntas() {
        return origenPreguntas;
    }

    public void setOrigenPreguntas(String origenPreguntas) {
        this.origenPreguntas = origenPreguntas;
    }

    public Long getLimiteDiarioLaborableSegundos() {
        return limiteDiarioLaborableSegundos;
    }

    public void setLimiteDiarioLaborableSegundos(Long limiteDiarioLaborableSegundos) {
        this.limiteDiarioLaborableSegundos = limiteDiarioLaborableSegundos;
    }

    public Long getLimiteDiarioFinDeSemanaSegundos() {
        return limiteDiarioFinDeSemanaSegundos;
    }

    public void setLimiteDiarioFinDeSemanaSegundos(Long limiteDiarioFinDeSemanaSegundos) {
        this.limiteDiarioFinDeSemanaSegundos = limiteDiarioFinDeSemanaSegundos;
    }

    public Long getBonificacionManualSegundos() {
        return bonificacionManualSegundos;
    }

    public void setBonificacionManualSegundos(Long bonificacionManualSegundos) {
        this.bonificacionManualSegundos = bonificacionManualSegundos;
    }

    public Long getMaximoBonificacionTrivialDiariaSegundos() {
        return maximoBonificacionTrivialDiariaSegundos;
    }

    public void setMaximoBonificacionTrivialDiariaSegundos(
            Long maximoBonificacionTrivialDiariaSegundos) {
        this.maximoBonificacionTrivialDiariaSegundos = maximoBonificacionTrivialDiariaSegundos;
    }

    public boolean isTriviaActivada() {
        return triviaActivada;
    }

    public void setTriviaActivada(boolean triviaActivada) {
        this.triviaActivada = triviaActivada;
    }
}
