package es.dam.controlparental.mapeador;

import es.dam.controlparental.dto.PoliticaDispositivoDto;
import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import org.springframework.stereotype.Component;

/** Conversión explícita de la entidad de política al contrato público. */
@Component
public class MapeadorPoliticaDispositivo {
    public PoliticaDispositivoDto aDto(PoliticaDispositivoEntidad entidad) {
        return new PoliticaDispositivoDto(
                entidad.getIdMenor(),
                entidad.getVersion(),
                entidad.getLimiteDiarioLaborableSegundos(),
                entidad.getLimiteDiarioFinDeSemanaSegundos(),
                entidad.getBonificacionManualSegundos(),
                entidad.getMaximoBonificacionTrivialDiariaSegundos(),
                entidad.getMaxMinutosGanadosSemana(),
                entidad.getMaxMinutosGanadosFinDeSemana(),
                entidad.getMinutosPorAcierto(),
                entidad.getModoCuestionario(),
                entidad.getNumeroPreguntas(),
                entidad.getOrigenPreguntas(),
                entidad.isTriviaActivada());
    }
}
