package es.dam.controlparental.config;

import es.dam.controlparental.seguridad.InterceptorAutorizacionFamilia;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registra el control de pertenencia a familia para las rutas existentes. */
@Configuration
public class ConfiguracionAutorizacionFamilia implements WebMvcConfigurer {
    private final InterceptorAutorizacionFamilia interceptor;

    public ConfiguracionAutorizacionFamilia(InterceptorAutorizacionFamilia interceptor) {
        this.interceptor = interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor).addPathPatterns("/api/tutores/**", "/api/menores/**");
    }
}
