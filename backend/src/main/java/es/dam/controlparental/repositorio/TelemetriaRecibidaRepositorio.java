package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.TelemetriaRecibidaEntidad;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Registro único de cada instantánea aceptada por dispositivo. */
public interface TelemetriaRecibidaRepositorio
        extends JpaRepository<TelemetriaRecibidaEntidad, Long> {
    Optional<TelemetriaRecibidaEntidad> findByIdDispositivoAndClaveIdempotencia(
            Long idDispositivo, UUID claveIdempotencia);

    @Modifying
    @Query(value = """
            insert into telemetria_recibida
                (id_dispositivo, clave_idempotencia, marca_temporal, huella_contenido,
                 creado_en, actualizado_en, version)
            values (:idDispositivo, :clave, :marcaTemporal, :huella, now(), now(), 0)
            on conflict (id_dispositivo, clave_idempotencia) do nothing
            """, nativeQuery = true)
    int insertarSiNoExiste(
            @Param("idDispositivo") Long idDispositivo,
            @Param("clave") UUID clave,
            @Param("marcaTemporal") java.time.LocalDateTime marcaTemporal,
            @Param("huella") String huella);
}
