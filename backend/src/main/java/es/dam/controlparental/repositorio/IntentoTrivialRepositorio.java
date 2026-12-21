package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.IntentoTrivialEntidad;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consultas de intentos y topes diarios de recompensas. */
public interface IntentoTrivialRepositorio extends JpaRepository<IntentoTrivialEntidad, Long> {
    Optional<IntentoTrivialEntidad> findByIdMenorAndClaveIdempotencia(
            Long idMenor, UUID claveIdempotencia);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select i from IntentoTrivialEntidad i
            where i.id = :idIntento and i.idMenor = :idMenor
            """)
    Optional<IntentoTrivialEntidad> bloquearPorIdYMenor(
            @Param("idIntento") Long idIntento,
            @Param("idMenor") Long idMenor);

    @Query(value = """
            select max(i.fecha_fin)
            from cuestionario i
            join (
                select cp.id_cuestionario, count(*) as cantidad_preguntas
                from cuestionario_pregunta cp
                group by cp.id_cuestionario
            ) p on p.id_cuestionario = i.id_cuestionario
            where i.id_menor = :idMenor
              and i.fecha_fin is not null
              and i.aciertos < ceil(p.cantidad_preguntas * 0.8)
            """, nativeQuery = true)
    LocalDateTime buscarFinDelUltimoIntentoFallido(@Param("idMenor") Long idMenor);

    @Query(value = """
            select coalesce(sum(i.minutos_ganados), 0)
            from cuestionario i
            join menor m on m.id_menor = i.id_menor
            where m.id_tutor = :idFamilia
              and i.id_menor = :idMenor
              and i.fecha_inicio >= :desde
              and i.fecha_inicio < :hasta
              and i.recompensa_aplicada = true
            """, nativeQuery = true)
    Long sumarMinutosGanadosDelDiaDeFamilia(
            @Param("idFamilia") Long idFamilia,
            @Param("idMenor") Long idMenor,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);

    @Query(value = """
            select count(*)
            from cuestionario i
            join menor m on m.id_menor = i.id_menor
            where m.id_tutor = :idFamilia
              and i.id_menor = :idMenor
              and i.fecha_inicio >= :desde
              and i.fecha_inicio < :hasta
            """, nativeQuery = true)
    long contarIntentosDelDiaDeFamilia(
            @Param("idFamilia") Long idFamilia,
            @Param("idMenor") Long idMenor,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);
}
