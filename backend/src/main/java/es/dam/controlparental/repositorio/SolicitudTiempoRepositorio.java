package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.SolicitudTiempoEntidad;
import es.dam.controlparental.model.EstadoSolicitudTiempo;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

/** Consultas de solicitudes propias de una familia o perfil de menor. */
public interface SolicitudTiempoRepositorio extends JpaRepository<SolicitudTiempoEntidad, Long> {
    List<SolicitudTiempoEntidad> findByIdFamiliaAndEstadoOrderByCreadoEnDesc(
            Long idFamilia, EstadoSolicitudTiempo estado);

    List<SolicitudTiempoEntidad> findByIdFamiliaAndIdMenorOrderByCreadoEnDesc(
            Long idFamilia, Long idMenor);

    long countByIdFamiliaAndIdMenorAndEstado(
            Long idFamilia, Long idMenor, EstadoSolicitudTiempo estado);

    Optional<SolicitudTiempoEntidad> findByIdAndIdFamilia(Long id, Long idFamilia);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select s from SolicitudTiempoEntidad s
            where s.id = :idSolicitud and s.idFamilia = :idFamilia
            """)
    Optional<SolicitudTiempoEntidad> bloquearPorIdYFamilia(
            @Param("idSolicitud") Long idSolicitud,
            @Param("idFamilia") Long idFamilia);

    @Modifying
    @Query(value = """
            update solicitud_tiempo
            set estado = 'EXPIRADA',
                resuelta_en = :resueltaEn,
                actualizado_en = :resueltaEn,
                version = version + 1
            where estado = 'PENDIENTE'
              and creado_en <= :limiteCreacion
            """, nativeQuery = true)
    int expirarPendientesVencidas(
            @Param("limiteCreacion") LocalDateTime limiteCreacion,
            @Param("resueltaEn") LocalDateTime resueltaEn);

    @Query(value = """
            select coalesce(sum(s.minutos_solicitados), 0)
            from solicitud_tiempo s
            where s.id_tutor = :idFamilia
              and s.id_menor = :idMenor
              and s.estado = 'APROBADA'
              and s.resuelta_en >= :desde
              and s.resuelta_en < :hasta
            """, nativeQuery = true)
    Long sumarMinutosAprobadosDelDiaDeFamilia(
            @Param("idFamilia") Long idFamilia,
            @Param("idMenor") Long idMenor,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);
}
