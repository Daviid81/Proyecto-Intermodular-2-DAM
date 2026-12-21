package es.dam.controlparental.service;

import es.dam.controlparental.dto.AplicacionInstaladaDto;
import es.dam.controlparental.dto.ConsumoAplicacionDto;
import es.dam.controlparental.dto.EstadoAplicacionDto;
import es.dam.controlparental.dto.InstantaneaUsoDto;
import es.dam.controlparental.dto.ResultadoInstantaneaUsoDto;
import es.dam.controlparental.dto.SolicitudRegistrarAplicacionesDto;
import es.dam.controlparental.entidad.AplicacionInstaladaEntidad;
import es.dam.controlparental.entidad.PoliticaDispositivoEntidad;
import es.dam.controlparental.entidad.TelemetriaRecibidaEntidad;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.mapeador.MapeadorAplicacionInstalada;
import es.dam.controlparental.model.EstadoBloqueo;
import es.dam.controlparental.repositorio.AplicacionInstaladaRepositorio;
import es.dam.controlparental.repositorio.IntentoTrivialRepositorio;
import es.dam.controlparental.repositorio.PoliticaDispositivoRepositorio;
import es.dam.controlparental.repositorio.SolicitudTiempoRepositorio;
import es.dam.controlparental.repositorio.TelemetriaRecibidaRepositorio;
import es.dam.controlparental.repositorio.UsoDiarioRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import es.dam.controlparental.seguridad.PrincipalSeguridadFamilia;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registra inventarios y fusiona instantáneas acumuladas de forma idempotente. */
@Service
public class ServicioTelemetria {
    private static final Duration DESFASE_FUTURO_MAXIMO = Duration.ofMinutes(5);
    private static final Duration ANTIGUEDAD_MAXIMA = Duration.ofDays(30);
    private static final long MAXIMO_SEGUNDOS_DIARIOS = 86_400L;

    private final AplicacionInstaladaRepositorio aplicaciones;
    private final UsoDiarioRepositorio usos;
    private final TelemetriaRecibidaRepositorio recibidas;
    private final PoliticaDispositivoRepositorio politicas;
    private final IntentoTrivialRepositorio intentos;
    private final SolicitudTiempoRepositorio solicitudes;
    private final ContextoSeguridadFamilia contexto;
    private final ProveedorReloj reloj;
    private final MapeadorAplicacionInstalada mapeadorAplicaciones;

    public ServicioTelemetria(
            AplicacionInstaladaRepositorio aplicaciones,
            UsoDiarioRepositorio usos,
            TelemetriaRecibidaRepositorio recibidas,
            PoliticaDispositivoRepositorio politicas,
            IntentoTrivialRepositorio intentos,
            SolicitudTiempoRepositorio solicitudes,
            ContextoSeguridadFamilia contexto,
            ProveedorReloj reloj,
            MapeadorAplicacionInstalada mapeadorAplicaciones) {
        this.aplicaciones = aplicaciones;
        this.usos = usos;
        this.recibidas = recibidas;
        this.politicas = politicas;
        this.intentos = intentos;
        this.solicitudes = solicitudes;
        this.contexto = contexto;
        this.reloj = reloj;
        this.mapeadorAplicaciones = mapeadorAplicaciones;
    }

    @Transactional
    public List<AplicacionInstaladaDto> registrarAplicacionesInstaladas(
            SolicitudRegistrarAplicacionesDto solicitud) {
        PrincipalSeguridadFamilia principal = contexto.exigirMenor();
        if (solicitud == null || solicitud.aplicaciones() == null
                || solicitud.aplicaciones().isEmpty()) {
            throw new SolicitudInvalidaException("Debe indicarse al menos una aplicación");
        }
        Set<String> paquetes = new HashSet<>();
        for (var aplicacion : solicitud.aplicaciones()) {
            if (aplicacion == null || aplicacion.paquete() == null || aplicacion.nombre() == null) {
                throw new SolicitudInvalidaException("Los datos de cada aplicación son obligatorios");
            }
            if (!paquetes.add(aplicacion.paquete())) {
                throw new SolicitudInvalidaException("No se permiten paquetes duplicados");
            }
            aplicaciones.sincronizarSinModificarBloqueo(
                    principal.menorId(), aplicacion.nombre().trim(), aplicacion.paquete());
        }
        return aplicaciones.findByIdMenorOrderByPaqueteAsc(principal.menorId()).stream()
                .map(mapeadorAplicaciones::aDto)
                .toList();
    }

    @Transactional
    public ResultadoInstantaneaUsoDto sincronizarInstantaneaUso(InstantaneaUsoDto instantanea) {
        PrincipalSeguridadFamilia principal = contexto.exigirMenor();
        validarInstantanea(instantanea);
        Instant ahora = reloj.ahora().toInstant(ZoneOffset.UTC);
        validarMarcaTemporal(instantanea.marcaTemporal(), ahora);
        validarConsumos(
                instantanea.consumos(),
                ahora.atZone(ZoneOffset.UTC).toLocalDate(),
                instantanea.marcaTemporal().atZone(ZoneOffset.UTC).toLocalDate());
        String huella = calcularHuella(instantanea);

        int insertado = recibidas.insertarSiNoExiste(
                principal.dispositivoId(),
                instantanea.claveIdempotencia(),
                LocalDateTime.ofInstant(instantanea.marcaTemporal(), ZoneOffset.UTC),
                huella);
        if (insertado == 0) {
            TelemetriaRecibidaEntidad existente = recibidas
                    .findByIdDispositivoAndClaveIdempotencia(
                            principal.dispositivoId(), instantanea.claveIdempotencia())
                    .orElseThrow(() -> new ConflictoException(
                            "No se pudo confirmar la clave de idempotencia"));
            if (!MessageDigest.isEqual(
                    existente.getHuellaContenido().getBytes(StandardCharsets.US_ASCII),
                    huella.getBytes(StandardCharsets.US_ASCII))) {
                throw new ConflictoException(
                        "La clave de idempotencia ya se utilizó con otro contenido");
            }
            return calcularResultado(principal, instantanea.claveIdempotencia(), true);
        }

        for (ConsumoAplicacionDto consumo : instantanea.consumos()) {
            AplicacionInstaladaEntidad aplicacion = aplicaciones
                    .findByIdMenorAndPaquete(principal.menorId(), consumo.paquete())
                    .orElseThrow(() -> new NoEncontradoException(
                            "La aplicación no está registrada en este dispositivo"));
            usos.registrarMaximoSegundosAcumulados(
                    aplicacion.getId(), consumo.fechaUso(), consumo.segundosAcumulados());
        }
        return calcularResultado(principal, instantanea.claveIdempotencia(), false);
    }

    @Transactional
    public EstadoBloqueo consultarEstadoBloqueoActual() {
        return calcularResumenUso(contexto.exigirMenor()).estado();
    }

    private void validarInstantanea(InstantaneaUsoDto instantanea) {
        if (instantanea == null || instantanea.claveIdempotencia() == null
                || instantanea.marcaTemporal() == null
                || instantanea.consumos() == null || instantanea.consumos().isEmpty()) {
            throw new SolicitudInvalidaException("La instantánea está incompleta");
        }
    }

    private void validarMarcaTemporal(Instant marca, Instant ahora) {
        if (marca.isAfter(ahora.plus(DESFASE_FUTURO_MAXIMO))) {
            throw new SolicitudInvalidaException(
                    "La marca temporal supera el desfase futuro permitido de cinco minutos");
        }
        if (marca.isBefore(ahora.minus(ANTIGUEDAD_MAXIMA))) {
            throw new SolicitudInvalidaException(
                    "La instantánea supera la antigüedad máxima de treinta días");
        }
    }

    private void validarConsumos(
            List<ConsumoAplicacionDto> consumos, LocalDate hoyUtc, LocalDate fechaInstantaneaUtc) {
        Set<String> claves = new HashSet<>();
        LocalDate fechaMinima = hoyUtc.minusDays(30);
        for (ConsumoAplicacionDto consumo : consumos) {
            if (consumo == null || consumo.paquete() == null || consumo.fechaUso() == null
                    || consumo.segundosAcumulados() == null) {
                throw new SolicitudInvalidaException("Cada consumo debe estar completo");
            }
            if (consumo.segundosAcumulados() < 0
                    || consumo.segundosAcumulados() > MAXIMO_SEGUNDOS_DIARIOS) {
                throw new SolicitudInvalidaException(
                        "El acumulado diario debe estar entre cero y 86400 segundos");
            }
            if (consumo.fechaUso().isBefore(fechaMinima)
                    || consumo.fechaUso().isAfter(hoyUtc)
                    || consumo.fechaUso().isAfter(fechaInstantaneaUtc)) {
                throw new SolicitudInvalidaException(
                        "La fecha de uso debe estar dentro de los últimos treinta días UTC");
            }
            if (!claves.add(consumo.paquete() + "\n" + consumo.fechaUso())) {
                throw new SolicitudInvalidaException(
                        "No se permiten consumos repetidos para la misma aplicación y fecha");
            }
        }
    }

    private String calcularHuella(InstantaneaUsoDto instantanea) {
        StringBuilder contenido = new StringBuilder(instantanea.marcaTemporal().toString());
        instantanea.consumos().stream()
                .sorted(Comparator.comparing(ConsumoAplicacionDto::fechaUso)
                        .thenComparing(ConsumoAplicacionDto::paquete))
                .forEach(consumo -> contenido.append('\n')
                        .append(consumo.fechaUso()).append('|')
                        .append(consumo.paquete()).append('|')
                        .append(consumo.segundosAcumulados()));
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(contenido.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }

    private ResultadoInstantaneaUsoDto calcularResultado(
            PrincipalSeguridadFamilia principal, UUID clave, boolean repetida) {
        ResumenUso resumen = calcularResumenUso(principal);
        List<EstadoAplicacionDto> estados = new ArrayList<>();
        for (AplicacionInstaladaEntidad aplicacion
                : aplicaciones.findByIdMenorOrderByPaqueteAsc(principal.menorId())) {
            EstadoBloqueo estado = aplicacion.isBloqueada()
                    || resumen.estado() == EstadoBloqueo.BLOQUEADO
                    ? EstadoBloqueo.BLOQUEADO
                    : EstadoBloqueo.ACTIVO;
            estados.add(new EstadoAplicacionDto(
                    aplicacion.getNombre(), aplicacion.getPaquete(), estado));
        }
        return new ResultadoInstantaneaUsoDto(
                clave,
                repetida,
                resumen.fecha(),
                resumen.segundosUsados(),
                resumen.limiteEfectivo(),
                resumen.estado(),
                List.copyOf(estados));
    }

    private ResumenUso calcularResumenUso(PrincipalSeguridadFamilia principal) {
        LocalDate hoyUtc = reloj.ahora().toLocalDate();
        PoliticaDispositivoEntidad politica = politicas
                .bloquearDeFamilia(principal.familiaId(), principal.menorId())
                .orElseThrow(() -> new NoEncontradoException("Política del menor no encontrada"));
        long segundosUsados = usos.sumarSegundosDelDia(principal.menorId(), hoyUtc);
        LocalDateTime desde = hoyUtc.atStartOfDay();
        LocalDateTime hasta = hoyUtc.plusDays(1).atStartOfDay();
        long segundosTrivial = intentos.sumarMinutosGanadosDelDiaDeFamilia(
                        principal.familiaId(), principal.menorId(), desde, hasta)
                * 60L;
        long minutosAprobados = solicitudes.sumarMinutosAprobadosDelDiaDeFamilia(
                principal.familiaId(), principal.menorId(), desde, hasta);
        long segundosAprobados = Math.multiplyExact(minutosAprobados, 60L);
        long bonificacionTrivial = Math.min(
                segundosTrivial, politica.getMaximoBonificacionTrivialDiariaSegundos());
        long limiteBase = hoyUtc.getDayOfWeek().getValue() >= 6
                ? politica.getLimiteDiarioFinDeSemanaSegundos()
                : politica.getLimiteDiarioLaborableSegundos();
        long limiteEfectivo = Math.addExact(
                Math.addExact(
                        Math.addExact(limiteBase, politica.getBonificacionManualSegundos()),
                        bonificacionTrivial),
                segundosAprobados);
        EstadoBloqueo estado = segundosUsados >= limiteEfectivo
                ? EstadoBloqueo.BLOQUEADO
                : EstadoBloqueo.ACTIVO;
        return new ResumenUso(hoyUtc, segundosUsados, limiteEfectivo, estado);
    }

    private record ResumenUso(
            LocalDate fecha, long segundosUsados, long limiteEfectivo, EstadoBloqueo estado) {
    }
}
