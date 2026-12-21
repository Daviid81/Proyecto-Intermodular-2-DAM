package es.dam.controlparental.seguridad;

import es.dam.controlparental.model.RolUsuario;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Resuelve la identidad y limita operaciones al rol y familia autenticados. */
@Component
public class ContextoSeguridadFamilia {
    public PrincipalSeguridadFamilia actual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null
                || !autenticacion.isAuthenticated()
                || !(autenticacion.getPrincipal() instanceof PrincipalSeguridadFamilia principal)) {
            throw new AuthenticationCredentialsNotFoundException("No hay una identidad familiar autenticada");
        }
        return principal;
    }

    public Long exigirTutor() {
        PrincipalSeguridadFamilia principal = actual();
        if (principal.rol() != RolUsuario.TUTOR || principal.familiaId() == null) {
            throw new AccessDeniedException("La operación requiere el rol TUTOR");
        }
        return principal.familiaId();
    }

    public PrincipalSeguridadFamilia exigirMenor() {
        PrincipalSeguridadFamilia principal = actual();
        if (principal.rol() != RolUsuario.MENOR
                || principal.familiaId() == null
                || principal.menorId() == null
                || principal.dispositivoId() == null) {
            throw new AccessDeniedException("La operación requiere un dispositivo MENOR vinculado");
        }
        return principal;
    }

    public void exigirFamilia(Long familiaId) {
        Long familiaAutenticada = exigirTutor();
        if (!familiaAutenticada.equals(familiaId)) {
            throw new AccessDeniedException("La familia no pertenece a la identidad autenticada");
        }
    }
}
