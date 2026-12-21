package es.dam.controlparental.service;

import es.dam.controlparental.dao.CuestionarioPreguntaDao;
import es.dam.controlparental.dao.MenorDao;
import es.dam.controlparental.dao.PreguntaTrivialDao;
import es.dam.controlparental.dao.PreguntaTrivialDao.PreguntaEncontrada;
import es.dam.controlparental.dto.EnviarIntentoTrivialDto;
import es.dam.controlparental.dto.PreguntaTrivialDto;
import es.dam.controlparental.dto.ResultadoIntentoTrivialDto;
import es.dam.controlparental.entidad.IntentoTrivialEntidad;
import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.repositorio.IntentoTrivialRepositorio;
import es.dam.controlparental.repositorio.PoliticaDispositivoRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import es.dam.controlparental.seguridad.PrincipalSeguridadFamilia;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sirve preguntas únicas recientes y calcula recompensas exclusivamente en el backend. */
@Service
public class ServicioTrivial {
    private static final long VENTANA_NO_REPETICION_DIAS = 7;
    private static final long ENFRIAMIENTO_FALLO_MINUTOS = 15;
    private static final int NUMERADOR_UMBRAL_ACIERTOS = 4;
    private static final int DENOMINADOR_UMBRAL_ACIERTOS = 5;

    private final PreguntaTrivialDao preguntas;
    private final CuestionarioPreguntaDao preguntasDeIntento;
    private final IntentoTrivialRepositorio intentos;
    private final PoliticaDispositivoRepositorio politicas;
    private final MenorDao menores;
    private final ContextoSeguridadFamilia contexto;
    private final ProveedorReloj reloj;

    public ServicioTrivial(
            PreguntaTrivialDao preguntas,
            CuestionarioPreguntaDao preguntasDeIntento,
            IntentoTrivialRepositorio intentos,
            PoliticaDispositivoRepositorio politicas,
            MenorDao menores,
            ContextoSeguridadFamilia contexto,
            ProveedorReloj reloj) {
        this.preguntas = preguntas;
        this.preguntasDeIntento = preguntasDeIntento;
        this.intentos = intentos;
        this.politicas = politicas;
        this.menores = menores;
        this.contexto = contexto;
        this.reloj = reloj;
    }

    @Transactional
    public List<PreguntaTrivialDto> obtenerPreguntasSinRepeticionReciente() {
        PrincipalSeguridadFamilia principal = contexto.exigirMenor();
        PoliticaDispositivoEntidad politica = bloquearPolitica(principal);
        exigirTriviaActivada(politica);
        LocalDateTime ahora = reloj.ahora();
        exigirSinEnfriamiento(principal.menorId(), ahora);
        var menor = menores.buscarPorId(principal.menorId())
                .filter(actual -> actual.getIdTutor().equals(principal.familiaId()))
                .orElseThrow(() -> new NoEncontradoException("Menor no encontrado"));
        List<PreguntaEncontrada> seleccionadas = preguntas.seleccionarSinRepeticionReciente(
                        principal.familiaId(),
                        principal.menorId(),
                        menor.getEdad(),
                        politica.getOrigenPreguntas(),
                        ahora.minusDays(VENTANA_NO_REPETICION_DIAS),
                        politica.getNumeroPreguntas())
                .stream()
                .sorted(Comparator.comparing(PreguntaEncontrada::id))
                .toList();
        if (seleccionadas.isEmpty()) {
            throw new ConflictoException("No hay preguntas disponibles fuera de la ventana reciente");
        }

        IntentoTrivialEntidad intento = intentos.saveAndFlush(
                new IntentoTrivialEntidad(principal.menorId()));
        List<Long> idPreguntas = seleccionadas.stream()
                .map(PreguntaEncontrada::id)
                .toList();
        preguntasDeIntento.insertarPreguntas(intento.getId(), idPreguntas);
        return convertirPreguntas(intento.getId(), seleccionadas);
    }

    @Transactional
    public ResultadoIntentoTrivialDto registrarIntentoYCalcularRecompensa(
            EnviarIntentoTrivialDto solicitud) {
        PrincipalSeguridadFamilia principal = contexto.exigirMenor();
        validarSolicitud(solicitud);
        String huella = calcularHuella(solicitud);

        ResultadoIntentoTrivialDto repeticion = buscarRepeticion(
                principal.menorId(), solicitud.claveIdempotencia(), huella);
        if (repeticion != null) {
            return repeticion;
        }

        PoliticaDispositivoEntidad politica = bloquearPolitica(principal);
        repeticion = buscarRepeticion(
                principal.menorId(), solicitud.claveIdempotencia(), huella);
        if (repeticion != null) {
            return repeticion;
        }
        exigirTriviaActivada(politica);
        LocalDateTime ahora = reloj.ahora();
        exigirSinEnfriamiento(principal.menorId(), ahora);

        IntentoTrivialEntidad intento = intentos
                .bloquearPorIdYMenor(solicitud.idCuestionario(), principal.menorId())
                .orElseThrow(() -> new NoEncontradoException("Intento de trivial no encontrado"));
        if (intento.getFinalizadoEn() != null || intento.getClaveIdempotencia() != null) {
            throw new ConflictoException("El intento ya fue resuelto");
        }

        List<Long> idsRegistrados = preguntasDeIntento.listarIdsDeIntento(intento.getId());
        validarRespuestas(idsRegistrados, solicitud.respuestas());
        int aciertos = 0;
        for (EnviarIntentoTrivialDto.RespuestaTrivialDto respuesta : solicitud.respuestas()) {
            boolean correcta = preguntas.esOpcionCorrecta(
                            respuesta.idPregunta(), respuesta.idOpcion())
                    .orElseThrow(() ->
                            new SolicitudInvalidaException("Una opción no pertenece a su pregunta"));
            if (preguntasDeIntento.registrarResultado(
                    intento.getId(), respuesta.idPregunta(), correcta) != 1) {
                throw new ConflictoException("El conjunto de preguntas del intento cambió");
            }
            if (correcta) {
                aciertos++;
            }
        }

        int totalPreguntas = idsRegistrados.size();
        int umbral = calcularUmbral(totalPreguntas);
        boolean superoUmbral = aciertos >= umbral;
        int minutosOtorgados = superoUmbral
                ? calcularMinutosOtorgados(principal, politica, aciertos, ahora.toLocalDate())
                : 0;
        intento.setAciertos(aciertos);
        intento.setMinutosGanados(minutosOtorgados);
        intento.setRecompensaAplicada(superoUmbral);
        intento.setClaveIdempotencia(solicitud.claveIdempotencia());
        intento.setHuellaPeticion(huella);
        intento.setFinalizadoEn(ahora);
        IntentoTrivialEntidad guardado = intentos.saveAndFlush(intento);
        return crearResultado(guardado, totalPreguntas, false);
    }

    private PoliticaDispositivoEntidad bloquearPolitica(PrincipalSeguridadFamilia principal) {
        return politicas.bloquearDeFamilia(principal.familiaId(), principal.menorId())
                .orElseThrow(() -> new NoEncontradoException("Política del menor no encontrada"));
    }

    private void exigirTriviaActivada(PoliticaDispositivoEntidad politica) {
        if (!politica.isTriviaActivada()) {
            throw new ConflictoException("El tutor no ha activado la trivia");
        }
    }

    private void exigirSinEnfriamiento(Long idMenor, LocalDateTime ahora) {
        LocalDateTime finFallido = intentos.buscarFinDelUltimoIntentoFallido(idMenor);
        if (finFallido != null) {
            LocalDateTime enfriamientoHasta = finFallido.plusMinutes(ENFRIAMIENTO_FALLO_MINUTOS);
            if (enfriamientoHasta.isAfter(ahora)) {
                throw new ConflictoException(
                        "Enfriamiento activo hasta " + enfriamientoHasta);
            }
        }
    }

    private void validarSolicitud(EnviarIntentoTrivialDto solicitud) {
        if (solicitud == null || solicitud.idCuestionario() == null
                || solicitud.claveIdempotencia() == null
                || solicitud.respuestas() == null || solicitud.respuestas().isEmpty()) {
            throw new SolicitudInvalidaException("El intento está incompleto");
        }
        if (solicitud.respuestas().stream().anyMatch(respuesta ->
                respuesta == null || respuesta.idPregunta() == null || respuesta.idOpcion() == null)) {
            throw new SolicitudInvalidaException("Cada respuesta debe incluir pregunta y opción");
        }
    }

    private void validarRespuestas(
            List<Long> idsRegistrados,
            List<EnviarIntentoTrivialDto.RespuestaTrivialDto> respuestas) {
        Set<Long> idsRespondidos = new HashSet<>();
        for (EnviarIntentoTrivialDto.RespuestaTrivialDto respuesta : respuestas) {
            if (!idsRespondidos.add(respuesta.idPregunta())) {
                throw new SolicitudInvalidaException("No se permiten respuestas duplicadas");
            }
        }
        if (idsRegistrados.isEmpty() || idsRespondidos.size() != idsRegistrados.size()
                || !idsRespondidos.equals(new HashSet<>(idsRegistrados))) {
            throw new SolicitudInvalidaException(
                    "Las respuestas deben cubrir exactamente las preguntas del intento");
        }
    }

    private int calcularMinutosOtorgados(
            PrincipalSeguridadFamilia principal,
            PoliticaDispositivoEntidad politica,
            int aciertos,
            LocalDate fecha) {
        LocalDateTime desde = fecha.atStartOfDay();
        LocalDateTime hasta = fecha.plusDays(1).atStartOfDay();
        long minutosYaOtorgados = intentos.sumarMinutosGanadosDelDiaDeFamilia(
                principal.familiaId(), principal.menorId(), desde, hasta);
        long limiteMinutos = politica.getMaximoBonificacionTrivialDiariaSegundos() / 60L;
        long minutosRestantes = Math.max(0L, limiteMinutos - minutosYaOtorgados);
        long minutosSolicitados = Math.multiplyExact(
                (long) aciertos, politica.getMinutosPorAcierto());
        return Math.toIntExact(Math.min(minutosSolicitados, minutosRestantes));
    }

    private int calcularUmbral(int totalPreguntas) {
        return (totalPreguntas * NUMERADOR_UMBRAL_ACIERTOS
                + DENOMINADOR_UMBRAL_ACIERTOS - 1)
                / DENOMINADOR_UMBRAL_ACIERTOS;
    }

    private List<PreguntaTrivialDto> convertirPreguntas(
            Long idCuestionario, List<PreguntaEncontrada> encontradas) {
        List<PreguntaTrivialDto> resultado = new ArrayList<>();
        for (PreguntaEncontrada pregunta : encontradas) {
            resultado.add(new PreguntaTrivialDto(
                    idCuestionario,
                    pregunta.id(),
                    pregunta.enunciado(),
                    preguntas.listarOpciones(pregunta.id())));
        }
        return List.copyOf(resultado);
    }

    private ResultadoIntentoTrivialDto buscarRepeticion(
            Long idMenor, UUID clave, String huella) {
        return intentos.findByIdMenorAndClaveIdempotencia(idMenor, clave)
                .map(existente -> {
                    if (!MessageDigest.isEqual(
                            existente.getHuellaPeticion().getBytes(StandardCharsets.US_ASCII),
                            huella.getBytes(StandardCharsets.US_ASCII))) {
                        throw new ConflictoException(
                                "La clave de idempotencia ya se utilizó con otras respuestas");
                    }
                    return crearResultado(
                            existente,
                            Math.toIntExact(preguntasDeIntento.contarPreguntas(existente.getId())),
                            true);
                })
                .orElse(null);
    }

    private ResultadoIntentoTrivialDto crearResultado(
            IntentoTrivialEntidad intento, int totalPreguntas, boolean repetido) {
        int umbral = calcularUmbral(totalPreguntas);
        boolean superoUmbral = intento.getAciertos() >= umbral;
        LocalDateTime enfriamientoHasta = superoUmbral
                ? null
                : intento.getFinalizadoEn().plusMinutes(ENFRIAMIENTO_FALLO_MINUTOS);
        return new ResultadoIntentoTrivialDto(
                intento.getId(),
                intento.getAciertos(),
                totalPreguntas,
                superoUmbral,
                intento.getMinutosGanados(),
                enfriamientoHasta,
                repetido);
    }

    private String calcularHuella(EnviarIntentoTrivialDto solicitud) {
        StringBuilder contenido = new StringBuilder(solicitud.idCuestionario().toString());
        solicitud.respuestas().stream()
                .sorted(Comparator.comparing(EnviarIntentoTrivialDto.RespuestaTrivialDto::idPregunta))
                .forEach(respuesta -> contenido.append('\n')
                        .append(respuesta.idPregunta()).append('|')
                        .append(respuesta.idOpcion()));
        try {
            return java.util.HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(contenido.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }
}
