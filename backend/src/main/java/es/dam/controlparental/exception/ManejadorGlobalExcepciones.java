package es.dam.controlparental.exception;

import es.dam.controlparental.dto.ErrorApiDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Devuelve errores HTTP consistentes y con un identificador de trazabilidad. */
@RestControllerAdvice
public class ManejadorGlobalExcepciones {
    private static final Logger LOGGER = LoggerFactory.getLogger(ManejadorGlobalExcepciones.class);

    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<ErrorApiDto> solicitudInvalida(
            SolicitudInvalidaException excepcion, HttpServletRequest solicitud) {
        return error(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", excepcion.getMessage(), solicitud);
    }

    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<ErrorApiDto> noEncontrado(
            NoEncontradoException excepcion, HttpServletRequest solicitud) {
        return error(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", excepcion.getMessage(), solicitud);
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorApiDto> conflicto(
            ConflictoException excepcion, HttpServletRequest solicitud) {
        return error(HttpStatus.CONFLICT, "CONFLICTO", excepcion.getMessage(), solicitud);
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorApiDto> credencialesInvalidas(
            CredencialesInvalidasException excepcion, HttpServletRequest solicitud) {
        return error(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", excepcion.getMessage(), solicitud);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorApiDto> autenticacionRequerida(
            AuthenticationException excepcion, HttpServletRequest solicitud) {
        return error(HttpStatus.UNAUTHORIZED, "AUTENTICACION_REQUERIDA",
                "Autenticación requerida", solicitud);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorApiDto> accesoDenegado(
            AccessDeniedException excepcion, HttpServletRequest solicitud) {
        return error(HttpStatus.FORBIDDEN, "ACCESO_DENEGADO", "Acceso denegado", solicitud);
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MethodArgumentNotValidException.class,
        ConstraintViolationException.class
    })
    public ResponseEntity<ErrorApiDto> solicitudMalFormada(Exception excepcion, HttpServletRequest solicitud) {
        return error(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", "Solicitud no válida", solicitud);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApiDto> errorInterno(
            Exception excepcion, HttpServletRequest solicitud) {
        ErrorApiDto error = ErrorApiDto.crear(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "ERROR_INTERNO",
                "Error interno del servidor",
                solicitud.getRequestURI());
        LOGGER.error("Error interno idTrazabilidad={}", error.idTrazabilidad(), excepcion);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, error);
    }

    private ResponseEntity<ErrorApiDto> error(
            HttpStatus estado, String codigo, String mensaje, HttpServletRequest solicitud) {
        ErrorApiDto error = ErrorApiDto.crear(
                estado.value(), codigo, mensaje, solicitud.getRequestURI());
        LOGGER.warn("Error API idTrazabilidad={} codigo={} ruta={}",
                error.idTrazabilidad(), codigo, error.ruta());
        return respuesta(estado, error);
    }

    private ResponseEntity<ErrorApiDto> respuesta(HttpStatus estado, ErrorApiDto error) {
        return ResponseEntity.status(estado)
                .header("X-Trace-Id", error.idTrazabilidad())
                .body(error);
    }
}
