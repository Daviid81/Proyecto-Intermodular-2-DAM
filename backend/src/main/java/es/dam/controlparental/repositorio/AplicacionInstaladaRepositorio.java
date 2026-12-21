package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.AplicacionInstaladaEntidad;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consulta y actualización segura de las aplicaciones detectadas en un dispositivo. */
public interface AplicacionInstaladaRepositorio
        extends JpaRepository<AplicacionInstaladaEntidad, Long> {
    List<AplicacionInstaladaEntidad> findByIdMenorOrderByPaqueteAsc(Long idMenor);

    Optional<AplicacionInstaladaEntidad> findByIdMenorAndPaquete(Long idMenor, String paquete);

    @Modifying
    @Query(value = """
            insert into aplicacion (id_menor, nombre, paquete)
            values (:idMenor, :nombre, :paquete)
            on conflict (id_menor, paquete) do update
            set nombre = excluded.nombre,
                actualizado_en = now(),
                version = aplicacion.version + 1
            """, nativeQuery = true)
    int sincronizarSinModificarBloqueo(
            @Param("idMenor") Long idMenor,
            @Param("nombre") String nombre,
            @Param("paquete") String paquete);
}
