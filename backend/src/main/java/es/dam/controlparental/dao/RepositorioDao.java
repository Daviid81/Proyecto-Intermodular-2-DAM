package es.dam.controlparental.dao;

import es.dam.controlparental.model.Repositorio;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioDao {
    private static final String COLUMNAS = "id_repositorio, id_tutor, nombre, descripcion, predeterminado, es_ia";
    private final JdbcTemplate jdbc;
    private final RowMapper<Repositorio> mapeador = (rs, fila) -> new Repositorio(rs.getObject("id_repositorio", Long.class), rs.getObject("id_tutor", Long.class), rs.getString("nombre"), rs.getString("descripcion"), rs.getBoolean("predeterminado"), rs.getBoolean("es_ia"));

    public RepositorioDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Repositorio insertar(Repositorio nuevo) {
        return jdbc.queryForObject("INSERT INTO repositorio (id_tutor, nombre, descripcion, predeterminado) VALUES (?, ?, ?, ?) RETURNING " + COLUMNAS,
                mapeador, nuevo.getIdTutor(), nuevo.getNombre(), nuevo.getDescripcion(), nuevo.getPredeterminado());
    }
    public Optional<Repositorio> buscarPorId(long id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM repositorio WHERE id_repositorio = ?", mapeador, id).stream().findFirst();
    }
    public List<Repositorio> listarPorTutor(long idTutor) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM repositorio WHERE id_tutor = ? ORDER BY id_repositorio", mapeador, idTutor);
    }
    public int actualizar(long id, String nombre, String descripcion, boolean predeterminado) {
        return jdbc.update("UPDATE repositorio SET nombre = ?, descripcion = ?, predeterminado = ? WHERE id_repositorio = ?", nombre, descripcion, predeterminado, id);
    }
    public int borrar(long id) {
        return jdbc.update("DELETE FROM repositorio WHERE id_repositorio = ?", id);
    }
}
