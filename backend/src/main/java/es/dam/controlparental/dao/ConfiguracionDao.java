package es.dam.controlparental.dao;

import es.dam.controlparental.model.Configuracion;
import es.dam.controlparental.model.ModoCuestionario;
import es.dam.controlparental.model.OrigenPreguntas;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ConfiguracionDao {
    private static final String COLUMNAS = "id_menor, tiempo_semana, tiempo_finde, max_ganados_semana, "
            + "max_ganados_finde, minutos_acierto, modo_cuestionario, num_preguntas, origen_preguntas";

    private final JdbcTemplate jdbc;

    private final RowMapper<Configuracion> mapeador = (rs, fila) -> new Configuracion(
            rs.getLong("id_menor"),
            rs.getInt("tiempo_semana"),
            rs.getInt("tiempo_finde"),
            rs.getInt("max_ganados_semana"),
            rs.getInt("max_ganados_finde"),
            rs.getInt("minutos_acierto"),
            ModoCuestionario.valueOf(rs.getString("modo_cuestionario")),
            rs.getInt("num_preguntas"),
            OrigenPreguntas.valueOf(rs.getString("origen_preguntas")));

    public ConfiguracionDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Crea la configuración con los valores por defecto; si ya existe no hace nada.
    public void crearPorDefecto(long idMenor) {
        jdbc.update("INSERT INTO configuracion (id_menor) VALUES (?) ON CONFLICT (id_menor) DO NOTHING", idMenor);
    }

    // Busca la configuración de un menor.
    public Optional<Configuracion> buscarPorMenor(long idMenor) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM configuracion WHERE id_menor = ?", mapeador, idMenor)
                .stream().findFirst();
    }

    // Cambia el tiempo de uso y devuelve las filas afectadas.
    public int actualizarTiempoUso(long idMenor, int tiempoSemana, int tiempoFinde) {
        return jdbc.update("UPDATE configuracion SET tiempo_semana = ?, tiempo_finde = ? WHERE id_menor = ?",
                tiempoSemana, tiempoFinde, idMenor);
    }

    // Cambia el origen de las preguntas y devuelve las filas afectadas.
    public int actualizarOrigen(long idMenor, OrigenPreguntas origen) {
        return jdbc.update("UPDATE configuracion SET origen_preguntas = ? WHERE id_menor = ?",
                origen.name(), idMenor);
    }

    // Cambia la modalidad del cuestionario y devuelve las filas afectadas.
    public int actualizarModalidad(long idMenor, int minutosAcierto, ModoCuestionario modoCuestionario) {
        return jdbc.update("UPDATE configuracion SET minutos_acierto = ?, modo_cuestionario = ? WHERE id_menor = ?",
                minutosAcierto, modoCuestionario.name(), idMenor);
    }

    // Cambia los límites de minutos ganados y el número de preguntas y devuelve las filas afectadas.
    public int actualizarLimites(long idMenor, int maxGanadosSemana, int maxGanadosFinde, int numPreguntas) {
        return jdbc.update("UPDATE configuracion SET max_ganados_semana = ?, max_ganados_finde = ?, "
                + "num_preguntas = ? WHERE id_menor = ?",
                maxGanadosSemana, maxGanadosFinde, numPreguntas, idMenor);
    }
}
