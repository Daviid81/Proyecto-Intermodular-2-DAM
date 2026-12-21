package es.dam.controlparental.service;

import es.dam.controlparental.dto.ParchePoliticaDto;
import es.dam.controlparental.dto.PoliticaDispositivoDto;
import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.mapeador.MapeadorPoliticaDispositivo;
import es.dam.controlparental.repositorio.PoliticaDispositivoRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consulta y actualización parcial de políticas bajo propiedad exclusiva del tutor. */
@Service
public class ServicioPolitica {
    private final PoliticaDispositivoRepositorio politicas;
    private final ContextoSeguridadFamilia contexto;
    private final MapeadorPoliticaDispositivo mapeador;

    public ServicioPolitica(
            PoliticaDispositivoRepositorio politicas,
            ContextoSeguridadFamilia contexto,
            MapeadorPoliticaDispositivo mapeador) {
        this.politicas = politicas;
        this.contexto = contexto;
        this.mapeador = mapeador;
    }

    @Transactional(readOnly = true)
    public PoliticaDispositivoDto consultarPolitica(Long idMenor) {
        Long idFamilia = contexto.exigirTutor();
        PoliticaDispositivoEntidad politica = politicas.buscarDeFamilia(idFamilia, idMenor)
                .orElseThrow(() -> new NoEncontradoException("Política del menor no encontrada"));
        return mapeador.aDto(politica);
    }

    @Transactional
    public PoliticaDispositivoDto actualizarPoliticaParcial(
            Long idMenor, ParchePoliticaDto parche) {
        validarParche(parche);
        Long idFamilia = contexto.exigirTutor();
        try {
            PoliticaDispositivoEntidad politica = politicas.bloquearDeFamilia(idFamilia, idMenor)
                    .orElseThrow(() ->
                            new NoEncontradoException("Política del menor no encontrada"));
            if (!parche.versionEsperada().equals(politica.getVersion())) {
                throw new ConflictoException("La política cambió; consulta su versión actual");
            }
            aplicar(parche, politica);
            return mapeador.aDto(politicas.saveAndFlush(politica));
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ConflictoException("La política cambió; consulta su versión actual");
        }
    }

    private void validarParche(ParchePoliticaDto parche) {
        if (parche == null || parche.versionEsperada() == null) {
            throw new SolicitudInvalidaException("Se requiere versionEsperada y un parche");
        }
        if (parche.sinCambios()) {
            throw new SolicitudInvalidaException("El parche debe incluir al menos un campo");
        }
        validarRango(parche.limiteDiarioLaborableSegundos(), 0, 86_400L);
        validarRango(parche.limiteDiarioFinDeSemanaSegundos(), 0, 86_400L);
        validarRango(parche.bonificacionManualSegundos(), 0, 86_400L);
        validarRango(parche.maximoBonificacionTrivialDiariaSegundos(), 0, 86_400L);
        validarRango(parche.maxMinutosGanadosSemana(), 0, 10_080);
        validarRango(parche.maxMinutosGanadosFinDeSemana(), 0, 10_080);
        validarRango(parche.minutosPorAcierto(), 1, 1_440);
        validarRango(parche.numeroPreguntas(), 1, 100);
        if (parche.modoCuestionario() != null
                && !parche.modoCuestionario().matches("LIBRE|BLOQUE_COMPLETO")) {
            throw new SolicitudInvalidaException("modoCuestionario no válido");
        }
        if (parche.origenPreguntas() != null
                && !parche.origenPreguntas().matches("IA|PROPIAS|MIXTAS")) {
            throw new SolicitudInvalidaException("origenPreguntas no válido");
        }
    }

    private void validarRango(Integer valor, int minimo, int maximo) {
        if (valor != null && (valor < minimo || valor > maximo)) {
            throw new SolicitudInvalidaException("Valor de política fuera de rango");
        }
    }

    private void validarRango(Long valor, long minimo, long maximo) {
        if (valor != null && (valor < minimo || valor > maximo)) {
            throw new SolicitudInvalidaException("Valor de política fuera de rango");
        }
    }

    private void aplicar(ParchePoliticaDto parche, PoliticaDispositivoEntidad politica) {
        if (parche.limiteDiarioLaborableSegundos() != null) {
            politica.setLimiteDiarioLaborableSegundos(parche.limiteDiarioLaborableSegundos());
        }
        if (parche.limiteDiarioFinDeSemanaSegundos() != null) {
            politica.setLimiteDiarioFinDeSemanaSegundos(parche.limiteDiarioFinDeSemanaSegundos());
        }
        if (parche.bonificacionManualSegundos() != null) {
            politica.setBonificacionManualSegundos(parche.bonificacionManualSegundos());
        }
        if (parche.maximoBonificacionTrivialDiariaSegundos() != null) {
            politica.setMaximoBonificacionTrivialDiariaSegundos(
                    parche.maximoBonificacionTrivialDiariaSegundos());
        }
        if (parche.maxMinutosGanadosSemana() != null) {
            politica.setMaxMinutosGanadosSemana(parche.maxMinutosGanadosSemana());
        }
        if (parche.maxMinutosGanadosFinDeSemana() != null) {
            politica.setMaxMinutosGanadosFinDeSemana(parche.maxMinutosGanadosFinDeSemana());
        }
        if (parche.minutosPorAcierto() != null) {
            politica.setMinutosPorAcierto(parche.minutosPorAcierto());
        }
        if (parche.modoCuestionario() != null) {
            politica.setModoCuestionario(parche.modoCuestionario());
        }
        if (parche.numeroPreguntas() != null) {
            politica.setNumeroPreguntas(parche.numeroPreguntas());
        }
        if (parche.origenPreguntas() != null) {
            politica.setOrigenPreguntas(parche.origenPreguntas());
        }
        if (parche.triviaActivada() != null) {
            politica.setTriviaActivada(parche.triviaActivada());
        }
    }
}
