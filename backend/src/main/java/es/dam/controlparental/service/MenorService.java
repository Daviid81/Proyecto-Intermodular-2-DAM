package es.dam.controlparental.service;

import es.dam.controlparental.dao.ConfiguracionDao;
import es.dam.controlparental.dao.MenorDao;
import es.dam.controlparental.dao.TutorDao;
import es.dam.controlparental.dto.MenorActualizarDto;
import es.dam.controlparental.dto.MenorCrearDto;
import es.dam.controlparental.dto.MenorRespuestaDto;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.model.Menor;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class MenorService {
    private static final int MAX_NOMBRE = 50;
    private static final int MAX_DISPOSITIVO = 100;
    private static final int EDAD_MIN = 12;
    private static final int EDAD_MAX = 16;

    private final MenorDao menorDao;
    private final TutorDao tutorDao;
    private final ConfiguracionDao configuracionDao;

    public MenorService(MenorDao menorDao, TutorDao tutorDao, ConfiguracionDao configuracionDao) {
        this.menorDao = menorDao;
        this.tutorDao = tutorDao;
        this.configuracionDao = configuracionDao;
    }

    public MenorRespuestaDto crear(long idTutor, MenorCrearDto datos) {
        if (datos == null) {
            throw new SolicitudInvalidaException("Faltan los datos del menor");
        }
        String nombre = validarNombre(datos.nombre());
        int edad = validarEdad(datos.edad());

        comprobarTutor(idTutor);
        if (menorDao.existeNombreEnTutor(idTutor, nombre)) {
            throw new ConflictoException("Este tutor ya tiene un menor con ese nombre");
        }
        Menor nuevo = new Menor(null, idTutor, nombre, edad, null);
        Menor creado;
        try {
            creado = menorDao.insertar(nuevo);
        } catch (DuplicateKeyException e) {
            // Por si otro menor igual se cuela entre la comprobación y el insert.
            throw new ConflictoException("Este tutor ya tiene un menor con ese nombre");
        }
        // Cada menor nace con su configuración por defecto.
        configuracionDao.crearPorDefecto(creado.getId());
        return aRespuesta(creado);
    }

    public List<MenorRespuestaDto> listarPorTutor(long idTutor) {
        comprobarTutor(idTutor);
        return menorDao.listarPorTutor(idTutor).stream().map(this::aRespuesta).toList();
    }

    public MenorRespuestaDto obtener(long id) {
        return aRespuesta(menorDao.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("Menor no encontrado")));
    }

    public MenorRespuestaDto actualizar(long id, MenorActualizarDto datos) {
        if (datos == null) {
            throw new SolicitudInvalidaException("Faltan los datos del menor");
        }
        String nombre = validarNombre(datos.nombre());
        int edad = validarEdad(datos.edad());
        String dispositivo = validarDispositivo(datos.idDispositivo());

        Menor actual = menorDao.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("Menor no encontrado"));
        if (menorDao.existeNombreEnTutorDeOtro(actual.getIdTutor(), nombre, id)) {
            throw new ConflictoException("Este tutor ya tiene un menor con ese nombre");
        }
        if (dispositivo != null && menorDao.existeDispositivoDeOtro(dispositivo, id)) {
            throw new ConflictoException("Ese dispositivo ya está vinculado a otro menor");
        }
        try {
            if (menorDao.actualizar(id, nombre, edad, dispositivo) == 0) {
                throw new NoEncontradoException("Menor no encontrado");
            }
        } catch (DuplicateKeyException e) {
            throw new ConflictoException("El nombre o el dispositivo ya existen");
        }
        return obtener(id);
    }

    public void borrar(long id) {
        if (menorDao.borrar(id) == 0) {
            throw new NoEncontradoException("Menor no encontrado");
        }
    }

    // Comprueba que el tutor existe.
    private void comprobarTutor(long idTutor) {
        if (tutorDao.buscarPorId(idTutor).isEmpty()) {
            throw new NoEncontradoException("Tutor no encontrado");
        }
    }

    // Comprueba el nombre y lo devuelve sin espacios sobrantes.
    private String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new SolicitudInvalidaException("El nombre no puede estar vacío");
        }
        String limpio = nombre.trim();
        if (limpio.length() > MAX_NOMBRE) {
            throw new SolicitudInvalidaException("El nombre no puede tener más de " + MAX_NOMBRE + " caracteres");
        }
        return limpio;
    }

    // Comprueba que la edad existe y está entre 12 y 16.
    private int validarEdad(Integer edad) {
        if (edad == null) {
            throw new SolicitudInvalidaException("La edad es obligatoria");
        }
        if (edad < EDAD_MIN || edad > EDAD_MAX) {
            throw new SolicitudInvalidaException("La edad debe estar entre " + EDAD_MIN + " y " + EDAD_MAX + " años");
        }
        return edad;
    }

    // El dispositivo es opcional: si viene vacío se guarda como null.
    private String validarDispositivo(String dispositivo) {
        if (dispositivo == null || dispositivo.isBlank()) {
            return null;
        }
        String limpio = dispositivo.trim();
        if (limpio.length() > MAX_DISPOSITIVO) {
            throw new SolicitudInvalidaException(
                    "El dispositivo no puede tener más de " + MAX_DISPOSITIVO + " caracteres");
        }
        return limpio;
    }

    private MenorRespuestaDto aRespuesta(Menor menor) {
        return new MenorRespuestaDto(menor.getId(), menor.getIdTutor(), menor.getNombre(), menor.getEdad(),
                menor.getIdDispositivo());
    }
}
