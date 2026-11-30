package es.dam.controlparental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.dam.controlparental.dao.TutorDao;
import es.dam.controlparental.dto.TutorLoginDto;
import es.dam.controlparental.dto.TutorRegistroDto;
import es.dam.controlparental.dto.TutorRespuestaDto;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.CredencialesInvalidasException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.model.Tutor;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class TutorServiceTest {
    private TutorDao dao;
    private BCryptPasswordEncoder codificador;
    private TutorService servicio;

    @BeforeEach
    void preparar() {
        dao = mock(TutorDao.class);
        codificador = new BCryptPasswordEncoder();
        servicio = new TutorService(dao, codificador);
    }

    @Test
    void registrarGuardaHashDistintoDeLaContrasena() {
        when(dao.insertar(any(Tutor.class))).thenAnswer(inv -> {
            Tutor t = inv.getArgument(0);
            t.setId(1L);
            t.setFechaRegistro(LocalDateTime.now());
            return t;
        });

        TutorRespuestaDto respuesta = servicio.registrar(new TutorRegistroDto("ana", "ana@correo.es", "secreta123"));

        ArgumentCaptor<Tutor> captor = ArgumentCaptor.forClass(Tutor.class);
        verify(dao).insertar(captor.capture());
        String hash = captor.getValue().getContrasena();
        assertNotEquals("secreta123", hash);
        assertTrue(codificador.matches("secreta123", hash));
        assertEquals(1L, respuesta.id());
        assertEquals("ana", respuesta.usuario());
    }

    @Test
    void registrarConUsuarioRepetidoDaConflicto() {
        when(dao.existeUsuario("ana")).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> servicio.registrar(new TutorRegistroDto("ana", "ana@correo.es", "secreta123")));
        verify(dao, never()).insertar(any());
    }

    @Test
    void registrarConContrasenaCortaSeRechaza() {
        assertThrows(SolicitudInvalidaException.class,
                () -> servicio.registrar(new TutorRegistroDto("ana", "ana@correo.es", "corta")));
        verify(dao, never()).insertar(any());
    }

    @Test
    void loginCorrectoDevuelveElTutor() {
        Tutor guardado = new Tutor(7L, "ana", "ana@correo.es", codificador.encode("secreta123"), LocalDateTime.now());
        when(dao.buscarPorUsuario("ana")).thenReturn(Optional.of(guardado));

        TutorRespuestaDto respuesta = servicio.login(new TutorLoginDto("ana", "secreta123"));

        assertEquals(7L, respuesta.id());
    }

    @Test
    void loginConContrasenaIncorrectaFalla() {
        Tutor guardado = new Tutor(7L, "ana", "ana@correo.es", codificador.encode("secreta123"), LocalDateTime.now());
        when(dao.buscarPorUsuario("ana")).thenReturn(Optional.of(guardado));

        CredencialesInvalidasException e = assertThrows(CredencialesInvalidasException.class,
                () -> servicio.login(new TutorLoginDto("ana", "otraClave99")));
        assertEquals("Usuario o contraseña incorrectos", e.getMessage());
    }

    @Test
    void loginConUsuarioInexistenteDaElMismoMensaje() {
        when(dao.buscarPorUsuario("nadie")).thenReturn(Optional.empty());

        CredencialesInvalidasException e = assertThrows(CredencialesInvalidasException.class,
                () -> servicio.login(new TutorLoginDto("nadie", "secreta123")));
        assertEquals("Usuario o contraseña incorrectos", e.getMessage());
    }
}
