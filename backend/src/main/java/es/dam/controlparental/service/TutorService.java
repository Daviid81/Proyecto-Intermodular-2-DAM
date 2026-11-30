package es.dam.controlparental.service;

import es.dam.controlparental.dao.TutorDao;
import es.dam.controlparental.dto.TutorActualizarDto;
import es.dam.controlparental.dto.TutorLoginDto;
import es.dam.controlparental.dto.TutorRegistroDto;
import es.dam.controlparental.dto.TutorRespuestaDto;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.CredencialesInvalidasException;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.model.Tutor;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class TutorService {
    private static final int MAX_USUARIO = 50;
    private static final int MAX_EMAIL = 120;
    private static final int MIN_CONTRASENA = 8;
    private static final String MENSAJE_LOGIN = "Usuario o contraseña incorrectos";

    private final TutorDao tutorDao;
    private final BCryptPasswordEncoder codificador;

    public TutorService(TutorDao tutorDao, BCryptPasswordEncoder codificador) {
        this.tutorDao = tutorDao;
        this.codificador = codificador;
    }

    public TutorRespuestaDto registrar(TutorRegistroDto datos) {
        if (datos == null) {
            throw new SolicitudInvalidaException("Faltan los datos del tutor");
        }
        String usuario = validarUsuario(datos.usuario());
        String email = validarEmail(datos.email());
        validarContrasena(datos.contrasena());

        if (tutorDao.existeUsuario(usuario)) {
            throw new ConflictoException("El usuario ya existe");
        }
        if (tutorDao.existeEmail(email)) {
            throw new ConflictoException("El email ya está registrado");
        }
        Tutor nuevo = new Tutor(null, usuario, email, codificador.encode(datos.contrasena()), null);
        try {
            return aRespuesta(tutorDao.insertar(nuevo));
        } catch (DuplicateKeyException e) {
            // Por si otro registro igual se cuela entre la comprobación y el insert.
            throw new ConflictoException("El usuario o el email ya existen");
        }
    }

    public TutorRespuestaDto login(TutorLoginDto datos) {
        if (datos == null || estaVacio(datos.usuario()) || estaVacio(datos.contrasena())) {
            throw new CredencialesInvalidasException(MENSAJE_LOGIN);
        }
        Tutor tutor = tutorDao.buscarPorUsuario(datos.usuario().trim())
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE_LOGIN));
        if (!codificador.matches(datos.contrasena(), tutor.getContrasena())) {
            throw new CredencialesInvalidasException(MENSAJE_LOGIN);
        }
        return aRespuesta(tutor);
    }

    public TutorRespuestaDto obtener(long id) {
        return aRespuesta(tutorDao.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("Tutor no encontrado")));
    }

    public List<TutorRespuestaDto> listar() {
        return tutorDao.listarTodos().stream().map(this::aRespuesta).toList();
    }

    public TutorRespuestaDto actualizar(long id, TutorActualizarDto datos) {
        if (datos == null) {
            throw new SolicitudInvalidaException("Faltan los datos del tutor");
        }
        String usuario = validarUsuario(datos.usuario());
        String email = validarEmail(datos.email());

        if (tutorDao.buscarPorId(id).isEmpty()) {
            throw new NoEncontradoException("Tutor no encontrado");
        }
        if (tutorDao.existeUsuarioDeOtro(usuario, id)) {
            throw new ConflictoException("El usuario ya existe");
        }
        if (tutorDao.existeEmailDeOtro(email, id)) {
            throw new ConflictoException("El email ya está registrado");
        }
        try {
            if (tutorDao.actualizar(id, usuario, email) == 0) {
                throw new NoEncontradoException("Tutor no encontrado");
            }
        } catch (DuplicateKeyException e) {
            throw new ConflictoException("El usuario o el email ya existen");
        }
        return obtener(id);
    }

    public void borrar(long id) {
        if (tutorDao.borrar(id) == 0) {
            throw new NoEncontradoException("Tutor no encontrado");
        }
    }

    // Comprueba el usuario y lo devuelve sin espacios sobrantes.
    private String validarUsuario(String usuario) {
        if (estaVacio(usuario)) {
            throw new SolicitudInvalidaException("El usuario no puede estar vacío");
        }
        String limpio = usuario.trim();
        if (limpio.length() > MAX_USUARIO) {
            throw new SolicitudInvalidaException("El usuario no puede tener más de " + MAX_USUARIO + " caracteres");
        }
        return limpio;
    }

    // Comprueba el email (con @ y un punto después) y lo devuelve sin espacios sobrantes.
    private String validarEmail(String email) {
        if (estaVacio(email)) {
            throw new SolicitudInvalidaException("El email no puede estar vacío");
        }
        String limpio = email.trim();
        if (limpio.length() > MAX_EMAIL) {
            throw new SolicitudInvalidaException("El email no puede tener más de " + MAX_EMAIL + " caracteres");
        }
        int arroba = limpio.indexOf('@');
        boolean formatoCorrecto = arroba > 0
                && arroba == limpio.lastIndexOf('@')
                && limpio.indexOf('.', arroba) > arroba + 1
                && !limpio.endsWith(".")
                && !limpio.contains(" ");
        if (!formatoCorrecto) {
            throw new SolicitudInvalidaException("El email no tiene un formato válido");
        }
        return limpio;
    }

    // Comprueba que la contraseña no esté vacía y tenga la longitud mínima.
    private void validarContrasena(String contrasena) {
        if (estaVacio(contrasena)) {
            throw new SolicitudInvalidaException("La contraseña no puede estar vacía");
        }
        if (contrasena.length() < MIN_CONTRASENA) {
            throw new SolicitudInvalidaException("La contraseña debe tener al menos " + MIN_CONTRASENA + " caracteres");
        }
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    // Convierte el tutor en la respuesta pública, sin contraseña ni hash.
    private TutorRespuestaDto aRespuesta(Tutor tutor) {
        return new TutorRespuestaDto(tutor.getId(), tutor.getUsuario(), tutor.getEmail(), tutor.getFechaRegistro());
    }
}
