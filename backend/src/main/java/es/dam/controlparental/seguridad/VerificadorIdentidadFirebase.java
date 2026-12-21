package es.dam.controlparental.seguridad;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

/** Valida firma, expiración, revocación y verificación del correo del tutor. */
@Component
public class VerificadorIdentidadFirebase {
    private final FirebaseAuth firebaseAuth;

    public VerificadorIdentidadFirebase(FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    public IdentidadVerificada verificar(String idToken) {
        if (idToken == null || idToken.isBlank()) {
            throw new BadCredentialsException("Falta el token de Firebase");
        }
        try {
            FirebaseToken token = firebaseAuth.verifyIdToken(idToken, true);
            Object emailVerificado = token.getClaims().get("email_verified");
            Object correo = token.getClaims().get("email");
            if (!Boolean.TRUE.equals(emailVerificado) || !(correo instanceof String email) || email.isBlank()) {
                throw new BadCredentialsException("La identidad requiere un correo verificado");
            }
            return new IdentidadVerificada(token.getUid(), email);
        } catch (FirebaseAuthException e) {
            throw new BadCredentialsException("El token de Firebase no es válido", e);
        } catch (IllegalArgumentException e) {
            throw new BadCredentialsException("El token de Firebase no es válido", e);
        }
    }
}
