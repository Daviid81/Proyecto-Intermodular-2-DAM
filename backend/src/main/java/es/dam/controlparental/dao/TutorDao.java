package es.dam.controlparental.dao;

import es.dam.controlparental.model.Tutor;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class TutorDao {
    private static final String COLUMNAS = "id_tutor, usuario, email, contrasena, fecha_registro";

    private final JdbcTemplate jdbc;

    private final RowMapper<Tutor> mapeador = (rs, fila) -> {
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        return new Tutor(
                rs.getLong("id_tutor"),
                rs.getString("usuario"),
                rs.getString("email"),
                rs.getString("contrasena"),
                fecha == null ? null : fecha.toLocalDateTime());
    };

    public TutorDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Inserta un tutor y lo devuelve con el id y la fecha que ha puesto la base de datos.
    public Tutor insertar(Tutor tutor) {
        return jdbc.queryForObject(
                "INSERT INTO tutor (usuario, email, contrasena) VALUES (?, ?, ?) RETURNING " + COLUMNAS,
                mapeador, tutor.getUsuario(), tutor.getEmail(), tutor.getContrasena());
    }

    // Busca un tutor por su id.
    public Optional<Tutor> buscarPorId(long id) {
        return primero("SELECT " + COLUMNAS + " FROM tutor WHERE id_tutor = ?", id);
    }

    // Busca un tutor por su nombre de usuario.
    public Optional<Tutor> buscarPorUsuario(String usuario) {
        return primero("SELECT " + COLUMNAS + " FROM tutor WHERE usuario = ?", usuario);
    }

    // Busca un tutor por su email.
    public Optional<Tutor> buscarPorEmail(String email) {
        return primero("SELECT " + COLUMNAS + " FROM tutor WHERE email = ?", email);
    }

    // Devuelve todos los tutores ordenados por id.
    public List<Tutor> listarTodos() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM tutor ORDER BY id_tutor", mapeador);
    }

    // Cambia el usuario y el email de un tutor y devuelve las filas afectadas.
    public int actualizar(long id, String usuario, String email) {
        return jdbc.update("UPDATE tutor SET usuario = ?, email = ? WHERE id_tutor = ?", usuario, email, id);
    }

    // Borra un tutor (la base de datos borra en cascada sus datos) y devuelve las filas afectadas.
    public int borrar(long id) {
        return jdbc.update("DELETE FROM tutor WHERE id_tutor = ?", id);
    }

    // Indica si ya existe un tutor con ese usuario.
    public boolean existeUsuario(String usuario) {
        return existe("SELECT EXISTS (SELECT 1 FROM tutor WHERE usuario = ?)", usuario);
    }

    // Indica si ya existe un tutor con ese email.
    public boolean existeEmail(String email) {
        return existe("SELECT EXISTS (SELECT 1 FROM tutor WHERE email = ?)", email);
    }

    // Indica si el usuario lo tiene otro tutor distinto del indicado.
    public boolean existeUsuarioDeOtro(String usuario, long id) {
        return existe("SELECT EXISTS (SELECT 1 FROM tutor WHERE usuario = ? AND id_tutor <> ?)", usuario, id);
    }

    // Indica si el email lo tiene otro tutor distinto del indicado.
    public boolean existeEmailDeOtro(String email, long id) {
        return existe("SELECT EXISTS (SELECT 1 FROM tutor WHERE email = ? AND id_tutor <> ?)", email, id);
    }

    private Optional<Tutor> primero(String sql, Object... parametros) {
        return jdbc.query(sql, mapeador, parametros).stream().findFirst();
    }

    private boolean existe(String sql, Object... parametros) {
        return Boolean.TRUE.equals(jdbc.queryForObject(sql, Boolean.class, parametros));
    }
}
