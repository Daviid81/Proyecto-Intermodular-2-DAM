package es.dam.controlparental.seguridad;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import es.dam.controlparental.model.RolUsuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class ReglasAutorizacionPoliticaTest {
    private final ReglasAutorizacionPolitica reglas =
            new ReglasAutorizacionPolitica(new ContextoSeguridadFamilia());

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void menorNoPuedeModificarCamposReservadosAlTutor() {
        autenticar(RolUsuario.MENOR, "ROLE_MENOR");

        assertThrows(AccessDeniedException.class, reglas::exigirTutorParaCambiarLimiteDiarioMinutos);
        assertThrows(AccessDeniedException.class, reglas::exigirTutorParaCambiarPaquetesBloqueados);
        assertThrows(AccessDeniedException.class, reglas::exigirTutorParaAplicarBonificacionManualMinutos);
        assertThrows(
                AccessDeniedException.class,
                reglas::exigirTutorParaCambiarMaximoBonificacionTrivialDiaria);
    }

    @Test
    void tutorPuedeModificarCamposDePolitica() {
        autenticar(RolUsuario.TUTOR, "ROLE_TUTOR");

        assertDoesNotThrow(reglas::exigirTutorParaCambiarLimiteDiarioMinutos);
        assertDoesNotThrow(reglas::exigirTutorParaCambiarPaquetesBloqueados);
        assertDoesNotThrow(reglas::exigirTutorParaAplicarBonificacionManualMinutos);
        assertDoesNotThrow(reglas::exigirTutorParaCambiarMaximoBonificacionTrivialDiaria);
    }

    private void autenticar(RolUsuario rol, String autoridad) {
        PrincipalSeguridadFamilia principal = new PrincipalSeguridadFamilia(
                rol, 7L, rol == RolUsuario.MENOR ? 12L : null, rol == RolUsuario.MENOR ? 4L : null, "prueba");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        principal, null, java.util.List.of(new SimpleGrantedAuthority(autoridad))));
    }
}
