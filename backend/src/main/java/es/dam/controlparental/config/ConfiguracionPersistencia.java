package es.dam.controlparental.config;

import java.security.SecureRandom;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Activa la auditoría temporal de las entidades JPA. */
@Configuration
@EnableJpaAuditing
public class ConfiguracionPersistencia {
    @Bean
    public SecureRandom generadorAleatorioSeguro() {
        return new SecureRandom();
    }
}
