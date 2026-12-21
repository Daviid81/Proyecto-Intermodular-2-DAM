package es.dam.controlparental.repositorio;

import es.dam.controlparental.entidad.FamiliaEntidad;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a los perfiles de tutor/familia. */
public interface FamiliaRepositorio extends JpaRepository<FamiliaEntidad, Long> {
    Optional<FamiliaEntidad> findByUsuarioIgnoreCase(String usuario);

    Optional<FamiliaEntidad> findByEmailIgnoreCase(String email);

    Optional<FamiliaEntidad> findByFirebaseUid(String firebaseUid);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from FamiliaEntidad f where f.email = :email")
    Optional<FamiliaEntidad> bloquearPorEmail(@Param("email") String email);
}
