package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.CodigoVinculacionEntidad;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Validación atómica de códigos vigentes y todavía no utilizados. */
public interface CodigoVinculacionRepositorio extends JpaRepository<CodigoVinculacionEntidad, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select c from CodigoVinculacionEntidad c
            where c.codigoHash = :codigoHash
              and c.expiraEn > :ahora
              and c.usadoEn is null
            """)
    Optional<CodigoVinculacionEntidad> bloquearCodigoVigenteNoUsado(
            @Param("codigoHash") String codigoHash, @Param("ahora") LocalDateTime ahora);

    @Modifying(clearAutomatically = true)
    @Query("""
            update CodigoVinculacionEntidad c
            set c.expiraEn = :ahora, c.version = c.version + 1
            where c.idFamilia = :idFamilia
              and c.idMenor = :idMenor
              and c.usadoEn is null
              and c.expiraEn > :ahora
            """)
    int expirarCodigosAnteriores(
            @Param("idFamilia") Long idFamilia,
            @Param("idMenor") Long idMenor,
            @Param("ahora") LocalDateTime ahora);

    long deleteByExpiraEnLessThan(LocalDateTime fechaLimite);
}
