package es.dam.controlparental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.dam.controlparental.dao.CuestionarioPreguntaDao;
import es.dam.controlparental.dao.MenorDao;
import es.dam.controlparental.dao.PreguntaTrivialDao;
import es.dam.controlparental.dto.EnviarIntentoTrivialDto;
import es.dam.controlparental.entidad.IntentoTrivialEntidad;
import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.model.RolUsuario;
import es.dam.controlparental.repositorio.IntentoTrivialRepositorio;
import es.dam.controlparental.repositorio.PoliticaDispositivoRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import es.dam.controlparental.seguridad.PrincipalSeguridadFamilia;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ServicioTrivialTest {
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 21, 12, 0);
    private static final List<Long> IDS_PREGUNTAS = List.of(1L, 2L, 3L, 4L, 5L);

    @Test
    void topeDiarioAgotadoImpideConcederMinutosAunqueSupereElUmbral() {
        Dependencias dependencias = new Dependencias();
        PoliticaDispositivoEntidad politica = politica(600L);
        IntentoTrivialEntidad intento = intentoAbierto(50L);
        dependencias.prepararEnvio(politica, intento, 5, 10L);

        var resultado = dependencias.servicio().registrarIntentoYCalcularRecompensa(
                solicitud(UUID.randomUUID(), 50L, true, true, true, true, true));

        assertTrue(resultado.superoUmbral());
        assertEquals(0, resultado.minutosOtorgados());
        assertNull(resultado.enfriamientoHasta());
        assertTrue(intento.isRecompensaAplicada());
        verify(dependencias.intentos).saveAndFlush(intento);
    }

    @Test
    void enfriamientoActivoImpideObtenerOtroIntento() {
        Dependencias dependencias = new Dependencias();
        when(dependencias.politicas.bloquearDeFamilia(7L, 12L))
                .thenReturn(Optional.of(politica(600L)));
        when(dependencias.intentos.buscarFinDelUltimoIntentoFallido(12L))
                .thenReturn(AHORA.minusMinutes(14));

        assertThrows(ConflictoException.class,
                () -> dependencias.servicio().obtenerPreguntasSinRepeticionReciente());
        verify(dependencias.preguntas, never())
                .seleccionarSinRepeticionReciente(any(), any(), any(Integer.class),
                        any(), any(), any(Integer.class));
        verify(dependencias.intentos, never()).saveAndFlush(any(IntentoTrivialEntidad.class));
    }

    @Test
    void triviaDesactivadaPorDefectoImpideCrearIntentos() {
        Dependencias dependencias = new Dependencias();
        PoliticaDispositivoEntidad politica = politica(600L);
        politica.setTriviaActivada(false);
        when(dependencias.politicas.bloquearDeFamilia(7L, 12L))
                .thenReturn(Optional.of(politica));

        assertThrows(ConflictoException.class,
                () -> dependencias.servicio().obtenerPreguntasSinRepeticionReciente());
        verify(dependencias.preguntas, never())
                .seleccionarSinRepeticionReciente(any(), any(), any(Integer.class),
                        any(), any(), any(Integer.class));
    }

    @Test
    void intentoDuplicadoConMismaClaveDevuelveResultadoSinRecalcularPremio() {
        Dependencias dependencias = new Dependencias();
        UUID clave = UUID.randomUUID();
        EnviarIntentoTrivialDto solicitud = solicitud(clave, 50L, true, true, true, true, false);
        IntentoTrivialEntidad anterior = intentoAbierto(50L);
        anterior.setAciertos(4);
        anterior.setMinutosGanados(8);
        anterior.setRecompensaAplicada(true);
        anterior.setFinalizadoEn(AHORA.minusMinutes(1));
        anterior.setClaveIdempotencia(clave);
        anterior.setHuellaPeticion(huella(solicitud));
        when(dependencias.intentos.findByIdMenorAndClaveIdempotencia(12L, clave))
                .thenReturn(Optional.of(anterior));
        when(dependencias.preguntasDeIntento.contarPreguntas(50L)).thenReturn(5L);

        var resultado = dependencias.servicio().registrarIntentoYCalcularRecompensa(solicitud);

        assertTrue(resultado.repetido());
        assertTrue(resultado.superoUmbral());
        assertEquals(8, resultado.minutosOtorgados());
        verify(dependencias.intentos, never()).saveAndFlush(any(IntentoTrivialEntidad.class));
        verify(dependencias.politicas, never()).bloquearDeFamilia(any(), any());
    }

    @Test
    void intentoAprobadoConSaldoDisponibleConcedeSoloLaRecompensaCalculada() {
        Dependencias dependencias = new Dependencias();
        PoliticaDispositivoEntidad politica = politica(1_800L);
        IntentoTrivialEntidad intento = intentoAbierto(50L);
        dependencias.prepararEnvio(politica, intento, 4, 20L);

        var resultado = dependencias.servicio().registrarIntentoYCalcularRecompensa(
                solicitud(UUID.randomUUID(), 50L, true, true, true, true, false));

        assertTrue(resultado.superoUmbral());
        assertEquals(8, resultado.minutosOtorgados());
        assertNull(resultado.enfriamientoHasta());
        assertEquals(4, intento.getAciertos());
        assertEquals(8, intento.getMinutosGanados());
        assertTrue(intento.isRecompensaAplicada());
        verify(dependencias.intentos).saveAndFlush(intento);
    }

    private static PoliticaDispositivoEntidad politica(long maximoSegundos) {
        PoliticaDispositivoEntidad politica = new PoliticaDispositivoEntidad(12L);
        politica.setTriviaActivada(true);
        politica.setOrigenPreguntas("IA");
        politica.setNumeroPreguntas(5);
        politica.setMinutosPorAcierto(2);
        politica.setMaximoBonificacionTrivialDiariaSegundos(maximoSegundos);
        return politica;
    }

    private static IntentoTrivialEntidad intentoAbierto(Long id) {
        IntentoTrivialEntidad intento = new IntentoTrivialEntidad(12L);
        ReflectionTestUtils.setField(intento, "id", id);
        return intento;
    }

    private static EnviarIntentoTrivialDto solicitud(
            UUID clave,
            Long idCuestionario,
            boolean... aciertos) {
        List<EnviarIntentoTrivialDto.RespuestaTrivialDto> respuestas =
                java.util.stream.IntStream.range(0, aciertos.length)
                        .mapToObj(indice -> new EnviarIntentoTrivialDto.RespuestaTrivialDto(
                                IDS_PREGUNTAS.get(indice),
                                aciertos[indice] ? 100L + indice : 200L + indice))
                        .toList();
        return new EnviarIntentoTrivialDto(idCuestionario, clave, respuestas);
    }

    private static String huella(EnviarIntentoTrivialDto solicitud) {
        String contenido = solicitud.idCuestionario() + solicitud.respuestas().stream()
                .sorted(java.util.Comparator.comparing(
                        EnviarIntentoTrivialDto.RespuestaTrivialDto::idPregunta))
                .map(respuesta -> "\n" + respuesta.idPregunta() + "|" + respuesta.idOpcion())
                .reduce("", String::concat);
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(contenido.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static final class Dependencias {
        final PreguntaTrivialDao preguntas = mock(PreguntaTrivialDao.class);
        final CuestionarioPreguntaDao preguntasDeIntento = mock(CuestionarioPreguntaDao.class);
        final IntentoTrivialRepositorio intentos = mock(IntentoTrivialRepositorio.class);
        final PoliticaDispositivoRepositorio politicas = mock(PoliticaDispositivoRepositorio.class);
        final MenorDao menores = mock(MenorDao.class);
        final ContextoSeguridadFamilia contexto = mock(ContextoSeguridadFamilia.class);
        final ProveedorReloj reloj = () -> AHORA;

        Dependencias() {
            when(contexto.exigirMenor()).thenReturn(
                    new PrincipalSeguridadFamilia(RolUsuario.MENOR, 7L, 12L, 31L, "menor"));
        }

        void prepararEnvio(
                PoliticaDispositivoEntidad politica,
                IntentoTrivialEntidad intento,
                int aciertos,
                long minutosYaOtorgados) {
            when(politicas.bloquearDeFamilia(7L, 12L)).thenReturn(Optional.of(politica));
            when(intentos.buscarFinDelUltimoIntentoFallido(12L)).thenReturn(null);
            when(intentos.findByIdMenorAndClaveIdempotencia(eq(12L), any(UUID.class)))
                    .thenReturn(Optional.empty());
            when(intentos.bloquearPorIdYMenor(50L, 12L)).thenReturn(Optional.of(intento));
            when(preguntasDeIntento.listarIdsDeIntento(50L)).thenReturn(IDS_PREGUNTAS);
            when(intentos.sumarMinutosGanadosDelDiaDeFamilia(
                    eq(7L), eq(12L), any(LocalDateTime.class), any(LocalDateTime.class)))
                    .thenReturn(minutosYaOtorgados);
            for (int indice = 0; indice < IDS_PREGUNTAS.size(); indice++) {
                boolean correcta = indice < aciertos;
                long idOpcion = correcta ? 100L + indice : 200L + indice;
                when(preguntas.esOpcionCorrecta(IDS_PREGUNTAS.get(indice), idOpcion))
                        .thenReturn(Optional.of(correcta));
                when(preguntasDeIntento.registrarResultado(
                        50L, IDS_PREGUNTAS.get(indice), correcta)).thenReturn(1);
            }
            when(intentos.saveAndFlush(intento)).thenReturn(intento);
        }

        ServicioTrivial servicio() {
            return new ServicioTrivial(
                    preguntas,
                    preguntasDeIntento,
                    intentos,
                    politicas,
                    menores,
                    contexto,
                    reloj);
        }
    }
}
