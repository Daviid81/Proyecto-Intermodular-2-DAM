package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consultas de política con bloqueo para serializar el cálculo de topes. */
public interface PoliticaDispositivoRepositorio
        extends JpaRepository<PoliticaDispositivoEntidad, Long> {
    @Query(value = """
            select p.* from configuracion p
            join menor m on m.id_menor = p.id_menor
            where m.id_tutor = :idFamilia and p.id_menor = :idMenor
            """, nativeQuery = true)
    Optional<PoliticaDispositivoEntidad> buscarDeFamilia(
            @Param("idFamilia") Long idFamilia, @Param("idMenor") Long idMenor);

    @Query(value = """
            select p.* from configuracion p
            join menor m on m.id_menor = p.id_menor
            where m.id_tutor = :idFamilia and p.id_menor = :idMenor
            for update of p
            """, nativeQuery = true)
    Optional<PoliticaDispositivoEntidad> bloquearDeFamilia(
            @Param("idFamilia") Long idFamilia, @Param("idMenor") Long idMenor);
}
