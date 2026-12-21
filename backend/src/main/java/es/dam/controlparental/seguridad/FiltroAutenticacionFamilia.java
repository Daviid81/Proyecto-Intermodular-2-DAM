package es.dam.controlparental.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.dam.controlparental.entidad.DispositivoEntidad;
import es.dam.controlparental.model.RolUsuario;
import es.dam.controlparental.repositorio.DispositivoRepositorio;
import es.dam.controlparental.service.ServicioIdentidadTutor;
import es.dam.controlparental.tiempo.ProveedorReloj;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

/** Autentica tutores con Firebase y menores mediante tokens opacos de dispositivo. */
public class FiltroAutenticacionFamilia extends OncePerRequestFilter {
    private static final String PREFIJO_DISPOSITIVO = "dvc_";

    private final VerificadorIdentidadFirebase verificadorFirebase;
    private final ServicioIdentidadTutor servicioIdentidadTutor;
    private final DispositivoRepositorio dispositivos;
    private final ProveedorReloj reloj;
    private final ObjectMapper json;

    public FiltroAutenticacionFamilia(
            VerificadorIdentidadFirebase verificadorFirebase,
            ServicioIdentidadTutor servicioIdentidadTutor,
            DispositivoRepositorio dispositivos,
            ProveedorReloj reloj,
            ObjectMapper json) {
        this.verificadorFirebase = verificadorFirebase;
        this.servicioIdentidadTutor = servicioIdentidadTutor;
        this.dispositivos = dispositivos;
        this.reloj = reloj;
        this.json = json;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest solicitud, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        String cabecera = solicitud.getHeader("Authorization");
        if (cabecera == null) {
            cadena.doFilter(solicitud, respuesta);
            return;
        }
        if (!cabecera.startsWith("Bearer ") || cabecera.length() <= 7) {
            EscritorErrorApi.escribir(
                    solicitud, respuesta, json, HttpStatus.UNAUTHORIZED,
                    "CREDENCIALES_INVALIDAS", "Credencial no válida");
            return;
        }

        try {
            String credencial = cabecera.substring(7).trim();
            PrincipalSeguridadFamilia principal = credencial.startsWith(PREFIJO_DISPOSITIVO)
                    ? autenticarDispositivo(credencial)
                    : autenticarTutor(credencial);
            var autoridad = new SimpleGrantedAuthority("ROLE_" + principal.rol().name());
            var autenticacion = new UsernamePasswordAuthenticationToken(
                    principal, null, List.of(autoridad));
            SecurityContextHolder.getContext().setAuthentication(autenticacion);
            cadena.doFilter(solicitud, respuesta);
        } catch (AuthenticationException e) {
            SecurityContextHolder.clearContext();
            EscritorErrorApi.escribir(
                    solicitud, respuesta, json, HttpStatus.UNAUTHORIZED,
                    "CREDENCIALES_INVALIDAS", "Credencial no válida");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private PrincipalSeguridadFamilia autenticarTutor(String idToken) {
        var identidad = verificadorFirebase.verificar(idToken);
        var familia = servicioIdentidadTutor.autenticar(identidad);
        return new PrincipalSeguridadFamilia(
                RolUsuario.TUTOR, familia.getId(), null, null, identidad.uid());
    }

    private PrincipalSeguridadFamilia autenticarDispositivo(String token) {
        DispositivoEntidad dispositivo = dispositivos.buscarCredencialVigente(
                        hashSha256(token), reloj.ahora())
                .orElseThrow(() -> new BadCredentialsException("Credencial de dispositivo no válida"));
        return new PrincipalSeguridadFamilia(
                RolUsuario.MENOR,
                dispositivo.getIdFamilia(),
                dispositivo.getIdMenor(),
                dispositivo.getId(),
                "dispositivo:" + dispositivo.getId());
    }

    private String hashSha256(String valor) {
        try {
            byte[] resumen = MessageDigest.getInstance("SHA-256")
                    .digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }
}
