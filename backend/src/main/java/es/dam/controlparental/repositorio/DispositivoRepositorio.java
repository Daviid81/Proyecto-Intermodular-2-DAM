package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.DispositivoEntidad;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consultas de dispositivos acotadas por familia, menor o identificador. */
public interface DispositivoRepositorio extends JpaRepository<DispositivoEntidad, Long> {
    List<DispositivoEntidad> findByIdFamiliaOrderByIdAsc(Long idFamilia);

    Optional<DispositivoEntidad> findByIdFamiliaAndIdMenor(Long idFamilia, Long idMenor);

    Optional<DispositivoEntidad> findByIdAndIdFamilia(Long id, Long idFamilia);

    Optional<DispositivoEntidad> findByIdentificador(String identificador);

    Optional<DispositivoEntidad> findByIdFamiliaAndIdentificador(Long idFamilia, String identificador);

    @Query("""
            select d from DispositivoEntidad d
            where d.tokenHash = :tokenHash
              and d.revocadoEn is null
              and d.tokenExpiraEn > :ahora
            """)
    Optional<DispositivoEntidad> buscarCredencialVigente(
            @Param("tokenHash") String tokenHash, @Param("ahora") LocalDateTime ahora);
}
