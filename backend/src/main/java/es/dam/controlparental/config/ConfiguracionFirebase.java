package es.dam.controlparental.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Inicializa Firebase Admin con credenciales de aplicación del entorno. */
@Configuration
public class ConfiguracionFirebase {
    @Bean
    public FirebaseApp firebaseApp(@Value("${firebase.project-id}") String idProyecto) throws IOException {
        FirebaseOptions opciones = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.getApplicationDefault())
                .setProjectId(idProyecto)
                .build();
        return FirebaseApp.initializeApp(opciones);
    }

    @Bean
    public FirebaseAuth firebaseAuth(FirebaseApp firebaseApp) {
        return FirebaseAuth.getInstance(firebaseApp);
    }
}
