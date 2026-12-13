package es.dam.controlparental.dao;

import es.dam.controlparental.model.Opcion;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class OpcionDao {
    private static final String COLUMNAS = "id_opcion, id_pregunta, texto, es_correcta";
    private final JdbcTemplate jdbc;
    private final RowMapper<Opcion> mapeador = (rs, fila) -> new Opcion(rs.getObject("id_opcion", Long.class), rs.getObject("id_pregunta", Long.class), rs.getString("texto"), rs.getBoolean("es_correcta"));

    public OpcionDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Opcion insertar(Opcion nuevo) {
        return jdbc.queryForObject("INSERT INTO opcion (id_pregunta, texto, es_correcta) VALUES (?, ?, ?) RETURNING " + COLUMNAS,
                mapeador, nuevo.getIdPregunta(), nuevo.getTexto(), nuevo.getEsCorrecta());
    }
    public Optional<Opcion> buscarPorId(long id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM opcion WHERE id_opcion = ?", mapeador, id).stream().findFirst();
    }
    public List<Opcion> listarPorPregunta(long idPregunta) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM opcion WHERE id_pregunta = ? ORDER BY id_opcion", mapeador, idPregunta);
    }
    public int actualizar(long id, String texto, boolean esCorrecta) {
        return jdbc.update("UPDATE opcion SET texto = ?, es_correcta = ? WHERE id_opcion = ?", texto, esCorrecta, id);
    }
    public int borrar(long id) {
        return jdbc.update("DELETE FROM opcion WHERE id_opcion = ?", id);
    }
}
