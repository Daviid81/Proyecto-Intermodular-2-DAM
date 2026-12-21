package es.dam.controlparental.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.dam.controlparental.repositorio.DispositivoRepositorio;
import es.dam.controlparental.seguridad.EscritorErrorApi;
import es.dam.controlparental.seguridad.FiltroAutenticacionFamilia;
import es.dam.controlparental.seguridad.VerificadorIdentidadFirebase;
import es.dam.controlparental.service.ServicioIdentidadTutor;
import es.dam.controlparental.tiempo.ProveedorReloj;
import jakarta.servlet.Filter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SeguridadConfig {
    @Bean
    public BCryptPasswordEncoder codificadorContrasenas() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FiltroAutenticacionFamilia filtroAutenticacionFamilia(
            VerificadorIdentidadFirebase verificador,
            ServicioIdentidadTutor servicioIdentidadTutor,
            DispositivoRepositorio dispositivos,
            ProveedorReloj reloj,
            ObjectMapper json) {
        return new FiltroAutenticacionFamilia(
                verificador, servicioIdentidadTutor, dispositivos, reloj, json);
    }

    @Bean
    public FilterRegistrationBean<Filter> desactivarRegistroServletDelFiltro(
            FiltroAutenticacionFamilia filtro) {
        FilterRegistrationBean<Filter> registro = new FilterRegistrationBean<>(filtro);
        registro.setEnabled(false);
        return registro;
    }

    @Bean
    public SecurityFilterChain cadenaSeguridad(
            HttpSecurity http, FiltroAutenticacionFamilia filtro, ObjectMapper json) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .httpBasic(configuracion -> configuracion.disable())
                .formLogin(configuracion -> configuracion.disable())
                .logout(configuracion -> configuracion.disable())
                .requestCache(configuracion -> configuracion.disable())
                .sessionManagement(configuracion ->
                        configuracion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(HttpMethod.GET, "/api/estado").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/tutores", "/api/tutores/login", "/api/vinculaciones/reclamar")
                        .permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((solicitud, respuesta, excepcion) ->
                                EscritorErrorApi.escribir(
                                        solicitud, respuesta, json, HttpStatus.UNAUTHORIZED,
                                        "AUTENTICACION_REQUERIDA", "Autenticación requerida"))
                        .accessDeniedHandler((solicitud, respuesta, excepcion) ->
                                EscritorErrorApi.escribir(
                                        solicitud, respuesta, json, HttpStatus.FORBIDDEN,
                                        "ACCESO_DENEGADO", "Acceso denegado")))
                .addFilterBefore(filtro, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
