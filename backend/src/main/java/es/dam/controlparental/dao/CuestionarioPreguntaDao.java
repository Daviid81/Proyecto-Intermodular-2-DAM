package es.dam.controlparental.dao;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persiste las preguntas incluidas en cada intento y sus resultados individuales. */
@Repository
public class CuestionarioPreguntaDao {
    private final JdbcTemplate jdbc;

    public CuestionarioPreguntaDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insertarPreguntas(Long idCuestionario, List<Long> idPreguntas) {
        jdbc.batchUpdate(
                "insert into cuestionario_pregunta (id_cuestionario, id_pregunta) values (?, ?)",
                idPreguntas,
                idPreguntas.size(),
                (sentencia, idPregunta) -> {
                    sentencia.setLong(1, idCuestionario);
                    sentencia.setLong(2, idPregunta);
                });
    }

    public List<Long> listarIdsDeIntento(Long idCuestionario) {
        return jdbc.query(
                """
                select id_pregunta
                from cuestionario_pregunta
                where id_cuestionario = ?
                order by id_pregunta
                """,
                (rs, fila) -> rs.getLong("id_pregunta"),
                idCuestionario);
    }

    public long contarPreguntas(Long idCuestionario) {
        Long cantidad = jdbc.queryForObject(
                "select count(*) from cuestionario_pregunta where id_cuestionario = ?",
                Long.class,
                idCuestionario);
        return cantidad == null ? 0L : cantidad;
    }

    public int registrarResultado(
            Long idCuestionario, Long idPregunta, boolean acertada) {
        return jdbc.update("""
                update cuestionario_pregunta
                set acertada = ?
                where id_cuestionario = ? and id_pregunta = ?
                """, acertada, idCuestionario, idPregunta);
    }
}
