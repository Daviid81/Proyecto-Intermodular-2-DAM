package es.dam.controlparental.seguridad;

import es.dam.controlparental.model.RolUsuario;
import java.security.Principal;

/** Identidad autenticada con su ámbito de familia y, si aplica, dispositivo. */
public record PrincipalSeguridadFamilia(
        RolUsuario rol,
        Long familiaId,
        Long menorId,
        Long dispositivoId,
        String sujeto) implements Principal {
    @Override
    public String getName() {
        return sujeto;
    }
}
