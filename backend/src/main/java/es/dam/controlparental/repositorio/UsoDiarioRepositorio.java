package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.UsoDiarioEntidad;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consultas de uso diario por aplicación y perfil de menor. */
public interface UsoDiarioRepositorio extends JpaRepository<UsoDiarioEntidad, Long> {
    @Query(value = """
            select coalesce(sum(u.minutos_usados), 0)
            from registro_uso u
            join aplicacion a on a.id_aplicacion = u.id_aplicacion
            join menor m on m.id_menor = a.id_menor
            where m.id_tutor = :idFamilia
              and m.id_menor = :idMenor
              and u.fecha = :fecha
            """, nativeQuery = true)
    Long sumarMinutosDelDiaDeFamilia(
            @Param("idFamilia") Long idFamilia,
            @Param("idMenor") Long idMenor,
            @Param("fecha") LocalDate fecha);

    @Query(value = """
            select coalesce(sum(u.segundos_usados), 0)
            from registro_uso u
            join aplicacion a on a.id_aplicacion = u.id_aplicacion
            where a.id_menor = :idMenor and u.fecha = :fecha
            """, nativeQuery = true)
    Long sumarSegundosDelDia(
            @Param("idMenor") Long idMenor,
            @Param("fecha") LocalDate fecha);

    @Modifying
    @Query(value = """
            insert into registro_uso
                (id_aplicacion, fecha, minutos_usados, segundos_usados,
                 creado_en, actualizado_en, version)
            values (:idAplicacion, :fecha, cast(:segundos / 60 as integer), :segundos,
                    now(), now(), 0)
            on conflict (id_aplicacion, fecha) do update
            set segundos_usados = greatest(registro_uso.segundos_usados, excluded.segundos_usados),
                minutos_usados = greatest(
                    registro_uso.minutos_usados,
                    cast(greatest(registro_uso.segundos_usados, excluded.segundos_usados) / 60 as integer)),
                actualizado_en = now(),
                version = registro_uso.version + 1
            """, nativeQuery = true)
    int registrarMaximoSegundosAcumulados(
            @Param("idAplicacion") Long idAplicacion,
            @Param("fecha") LocalDate fecha,
            @Param("segundos") Long segundos);
}
