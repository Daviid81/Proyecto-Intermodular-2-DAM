package es.dam.controlparental.service;

import es.dam.controlparental.exception.NoEncontradoException;
import java.sql.SQLException;
import org.springframework.dao.DataIntegrityViolationException;

final class ClaveForanea {
    private ClaveForanea() {}

    static RuntimeException padreNoEncontrado(DataIntegrityViolationException error, String mensaje) {
        if (error.getMostSpecificCause() instanceof SQLException sql && "23503".equals(sql.getSQLState())) {
            return new NoEncontradoException(mensaje);
        }
        return error;
    }
}
