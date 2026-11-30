package es.dam.controlparental.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class SeguridadConfig {

    // Codificador usado para cifrar y comprobar las contraseñas con BCrypt.
    @Bean
    public BCryptPasswordEncoder codificadorContrasenas() {
        return new BCryptPasswordEncoder();
    }
}
