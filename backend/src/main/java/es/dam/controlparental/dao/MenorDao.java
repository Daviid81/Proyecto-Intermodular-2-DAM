package es.dam.controlparental.dao;

import es.dam.controlparental.model.Menor;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class MenorDao {
    private static final String COLUMNAS = "id_menor, id_tutor, nombre, edad, id_dispositivo";

    private final JdbcTemplate jdbc;

    private final RowMapper<Menor> mapeador = (rs, fila) -> new Menor(
            rs.getLong("id_menor"),
            rs.getLong("id_tutor"),
            rs.getString("nombre"),
            rs.getInt("edad"),
            rs.getString("id_dispositivo"));

    public MenorDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Inserta un menor y lo devuelve con el id que ha puesto la base de datos.
    public Menor insertar(Menor menor) {
        return jdbc.queryForObject(
                "INSERT INTO menor (id_tutor, nombre, edad, id_dispositivo) VALUES (?, ?, ?, ?) RETURNING " + COLUMNAS,
                mapeador, menor.getIdTutor(), menor.getNombre(), menor.getEdad(), menor.getIdDispositivo());
    }

    // Busca un menor por su id.
    public Optional<Menor> buscarPorId(long id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM menor WHERE id_menor = ?", mapeador, id)
                .stream().findFirst();
    }

    // Devuelve los menores de un tutor ordenados por id.
    public List<Menor> listarPorTutor(long idTutor) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM menor WHERE id_tutor = ? ORDER BY id_menor",
                mapeador, idTutor);
    }

    // Cambia el nombre, la edad y el dispositivo de un menor y devuelve las filas afectadas.
    public int actualizar(long id, String nombre, int edad, String idDispositivo) {
        return jdbc.update("UPDATE menor SET nombre = ?, edad = ?, id_dispositivo = ? WHERE id_menor = ?",
                nombre, edad, idDispositivo, id);
    }

    // Borra un menor y devuelve las filas afectadas.
    public int borrar(long id) {
        return jdbc.update("DELETE FROM menor WHERE id_menor = ?", id);
    }

    // Indica si el tutor ya tiene un menor con ese nombre.
    public boolean existeNombreEnTutor(long idTutor, String nombre) {
        return existe("SELECT EXISTS (SELECT 1 FROM menor WHERE id_tutor = ? AND nombre = ?)", idTutor, nombre);
    }

    // Indica si el tutor tiene otro menor distinto del indicado con ese nombre.
    public boolean existeNombreEnTutorDeOtro(long idTutor, String nombre, long idMenor) {
        return existe("SELECT EXISTS (SELECT 1 FROM menor WHERE id_tutor = ? AND nombre = ? AND id_menor <> ?)",
                idTutor, nombre, idMenor);
    }

    // Indica si ese dispositivo ya está vinculado a otro menor distinto del indicado.
    public boolean existeDispositivoDeOtro(String idDispositivo, long idMenor) {
        return existe("SELECT EXISTS (SELECT 1 FROM menor WHERE id_dispositivo = ? AND id_menor <> ?)",
                idDispositivo, idMenor);
    }

    private boolean existe(String sql, Object... parametros) {
        return Boolean.TRUE.equals(jdbc.queryForObject(sql, Boolean.class, parametros));
    }
}
