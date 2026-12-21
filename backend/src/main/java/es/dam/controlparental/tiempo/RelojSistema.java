package es.dam.controlparental.tiempo;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Component;

/** Reloj de sistema con timestamps normalizados a UTC. */
@Component
public class RelojSistema implements ProveedorReloj {
    private final Clock reloj;

    public RelojSistema() {
        this(Clock.systemUTC());
    }

    RelojSistema(Clock reloj) {
        this.reloj = reloj;
    }

    @Override
    public LocalDateTime ahora() {
        return LocalDateTime.now(reloj.withZone(ZoneOffset.UTC));
    }
}
