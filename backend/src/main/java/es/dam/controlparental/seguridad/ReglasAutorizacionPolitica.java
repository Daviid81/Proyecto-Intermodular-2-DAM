package es.dam.controlparental.seguridad;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

/** Restricciones explícitas para campos que solo puede cambiar el tutor. */
@Component
public class ReglasAutorizacionPolitica {
    private final ContextoSeguridadFamilia contexto;

    public ReglasAutorizacionPolitica(ContextoSeguridadFamilia contexto) {
        this.contexto = contexto;
    }

    @PreAuthorize("hasAuthority('ROLE_TUTOR')")
    public void exigirTutorParaCambiarLimiteDiarioMinutos() {
        contexto.exigirTutor();
    }

    @PreAuthorize("hasAuthority('ROLE_TUTOR')")
    public void exigirTutorParaCambiarPaquetesBloqueados() {
        contexto.exigirTutor();
    }

    @PreAuthorize("hasAuthority('ROLE_TUTOR')")
    public void exigirTutorParaAplicarBonificacionManualMinutos() {
        contexto.exigirTutor();
    }

    @PreAuthorize("hasAuthority('ROLE_TUTOR')")
    public void exigirTutorParaCambiarMaximoBonificacionTrivialDiaria() {
        contexto.exigirTutor();
    }
}
