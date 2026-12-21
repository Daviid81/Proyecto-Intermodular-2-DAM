package es.dam.controlparental.dao;

import es.dam.controlparental.dto.PreguntaTrivialDto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Consultas de preguntas y opciones sin exponer la respuesta correcta al dispositivo. */
@Repository
public class PreguntaTrivialDao {
    private final JdbcTemplate jdbc;

    public PreguntaTrivialDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<PreguntaEncontrada> seleccionarSinRepeticionReciente(
            Long idFamilia,
            Long idMenor,
            int edad,
            String origen,
            LocalDateTime desde,
            int limite) {
        return jdbc.query("""
                select p.id_pregunta, p.enunciado
                from pregunta p
                where (
                    (p.tipo = 'GENERAL' and p.id_tutor is null and p.edad_objetivo = ?
                        and ? in ('IA', 'MIXTAS'))
                    or
                    (p.tipo = 'PROPIA' and p.id_tutor = ?
                        and ? in ('PROPIAS', 'MIXTAS'))
                )
                and exists (
                    select 1
                    from opcion o
                    where o.id_pregunta = p.id_pregunta
                    group by o.id_pregunta
                    having count(*) >= 2
                       and sum(case when o.es_correcta then 1 else 0 end) = 1
                )
                and not exists (
                    select 1
                    from cuestionario_pregunta cp
                    join cuestionario c on c.id_cuestionario = cp.id_cuestionario
                    where cp.id_pregunta = p.id_pregunta
                      and c.id_menor = ?
                      and c.fecha_inicio >= ?
                )
                order by random()
                limit ?
                """,
                (rs, fila) -> new PreguntaEncontrada(
                        rs.getLong("id_pregunta"), rs.getString("enunciado")),
                edad, origen, idFamilia, origen, idMenor, desde, limite);
    }

    public List<PreguntaEncontrada> buscarPreguntasDeIntento(Long idCuestionario) {
        return jdbc.query("""
                select p.id_pregunta, p.enunciado
                from cuestionario_pregunta cp
                join pregunta p on p.id_pregunta = cp.id_pregunta
                where cp.id_cuestionario = ?
                order by p.id_pregunta
                """,
                (rs, fila) -> new PreguntaEncontrada(
                        rs.getLong("id_pregunta"), rs.getString("enunciado")),
                idCuestionario);
    }

    public List<PreguntaTrivialDto.OpcionTrivialDto> listarOpciones(Long idPregunta) {
        return jdbc.query("""
                select id_opcion, texto
                from opcion
                where id_pregunta = ?
                order by id_opcion
                """,
                (rs, fila) -> new PreguntaTrivialDto.OpcionTrivialDto(
                        rs.getLong("id_opcion"), rs.getString("texto")),
                idPregunta);
    }

    public Optional<Boolean> esOpcionCorrecta(Long idPregunta, Long idOpcion) {
        return jdbc.query("""
                select es_correcta
                from opcion
                where id_pregunta = ? and id_opcion = ?
                """,
                (rs, fila) -> rs.getBoolean("es_correcta"),
                idPregunta, idOpcion).stream().findFirst();
    }

    public record PreguntaEncontrada(Long id, String enunciado) {
    }
}
