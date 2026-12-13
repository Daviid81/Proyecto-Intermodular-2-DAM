package es.dam.controlparental.dao;

import java.time.LocalDateTime;
import es.dam.controlparental.model.Pregunta;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class PreguntaDao {
    private static final String COLUMNAS = "id_pregunta, id_repositorio, id_tutor, tipo, enunciado, justificacion, edad_objetivo, fecha_creacion";
    private final JdbcTemplate jdbc;
    private final RowMapper<Pregunta> mapeador = (rs, fila) -> new Pregunta(rs.getObject("id_pregunta", Long.class), rs.getObject("id_repositorio", Long.class), rs.getObject("id_tutor", Long.class), rs.getString("tipo"), rs.getString("enunciado"), rs.getString("justificacion"), rs.getObject("edad_objetivo", Integer.class), rs.getObject("fecha_creacion", LocalDateTime.class));

    public PreguntaDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Pregunta insertar(Pregunta nuevo) {
        return jdbc.queryForObject("INSERT INTO pregunta (id_repositorio, id_tutor, tipo, enunciado, justificacion, edad_objetivo) VALUES (?, ?, ?, ?, ?, ?) RETURNING " + COLUMNAS,
                mapeador, nuevo.getIdRepositorio(), nuevo.getIdTutor(), nuevo.getTipo(), nuevo.getEnunciado(), nuevo.getJustificacion(), nuevo.getEdadObjetivo());
    }
    public Optional<Pregunta> buscarPorId(long id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM pregunta WHERE id_pregunta = ?", mapeador, id).stream().findFirst();
    }
    public List<Pregunta> listarPorRepositorio(long idRepositorio) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM pregunta WHERE id_repositorio = ? ORDER BY id_pregunta", mapeador, idRepositorio);
    }
    public int actualizar(long id, String enunciado, String justificacion, Integer edadObjetivo) {
        return jdbc.update("UPDATE pregunta SET enunciado = ?, justificacion = ?, edad_objetivo = ? WHERE id_pregunta = ?", enunciado, justificacion, edadObjetivo, id);
    }
    public int borrar(long id) {
        return jdbc.update("DELETE FROM pregunta WHERE id_pregunta = ?", id);
    }
}
