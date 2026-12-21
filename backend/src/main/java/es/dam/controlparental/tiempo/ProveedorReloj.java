package es.dam.controlparental.tiempo;

import java.time.LocalDateTime;

/** Fuente de tiempo sustituible en pruebas. */
@FunctionalInterface
public interface ProveedorReloj {
    LocalDateTime ahora();
}
