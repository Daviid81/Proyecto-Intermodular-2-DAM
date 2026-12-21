package es.dam.controlparental.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.dam.controlparental.entidad.DispositivoEntidad;
import es.dam.controlparental.model.RolUsuario;
import es.dam.controlparental.repositorio.DispositivoRepositorio;
import es.dam.controlparental.service.ServicioIdentidadTutor;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

class FiltroAutenticacionFamiliaTest {
    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tokenDispositivoSiempreProduceRolMenorYNoTutor() throws Exception {
        var verificador = mock(VerificadorIdentidadFirebase.class);
        var identidadTutor = mock(ServicioIdentidadTutor.class);
        var dispositivos = mock(DispositivoRepositorio.class);
        var reloj = mock(ProveedorReloj.class);
        var ahora = LocalDateTime.of(2026, 12, 21, 12, 0);
        var dispositivo = mock(DispositivoEntidad.class);
        when(reloj.ahora()).thenReturn(ahora);
        when(dispositivos.buscarCredencialVigente(anyString(), eq(ahora)))
                .thenReturn(Optional.of(dispositivo));
        when(dispositivo.getIdFamilia()).thenReturn(7L);
        when(dispositivo.getIdMenor()).thenReturn(12L);
        when(dispositivo.getId()).thenReturn(31L);

        var filtro = new FiltroAutenticacionFamilia(
                verificador, identidadTutor, dispositivos, reloj, crearObjectMapper());
        var solicitud = new MockHttpServletRequest("GET", "/api/menores/12");
        solicitud.addHeader("Authorization", "Bearer dvc_token-opaco");
        var respuesta = new MockHttpServletResponse();
        filtro.doFilter(solicitud, respuesta, (peticion, response) -> {
            var autenticacion = SecurityContextHolder.getContext().getAuthentication();
            var principal = assertInstanceOf(
                    PrincipalSeguridadFamilia.class, autenticacion.getPrincipal());
            assertEquals(RolUsuario.MENOR, principal.rol());
            assertEquals(7L, principal.familiaId());
            assertEquals(12L, principal.menorId());
            assertEquals(31L, principal.dispositivoId());
            assertEquals("ROLE_MENOR", autenticacion.getAuthorities().iterator().next().getAuthority());
        });

        assertEquals(200, respuesta.getStatus());
        verify(verificador, never()).verificar(anyString());
    }

    @Test
    void credencialMalFormadaDevuelveErrorApiConTrazabilidad() throws Exception {
        var filtro = new FiltroAutenticacionFamilia(
                mock(VerificadorIdentidadFirebase.class),
                mock(ServicioIdentidadTutor.class),
                mock(DispositivoRepositorio.class),
                mock(ProveedorReloj.class),
                crearObjectMapper());
        var solicitud = new MockHttpServletRequest("GET", "/api/estado");
        solicitud.addHeader("Authorization", "Basic token");
        var respuesta = new MockHttpServletResponse();

        filtro.doFilter(solicitud, respuesta, (peticion, response) -> {
            throw new AssertionError("No debe continuar con una credencial mal formada");
        });

        var cuerpo = crearObjectMapper().readTree(respuesta.getContentAsString());
        assertEquals(401, respuesta.getStatus());
        assertEquals("CREDENCIALES_INVALIDAS", cuerpo.get("codigo").asText());
        assertTrue(cuerpo.get("idTrazabilidad").asText().length() > 0);
        assertEquals(cuerpo.get("idTrazabilidad").asText(), respuesta.getHeader("X-Trace-Id"));
    }

    private ObjectMapper crearObjectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }
}
