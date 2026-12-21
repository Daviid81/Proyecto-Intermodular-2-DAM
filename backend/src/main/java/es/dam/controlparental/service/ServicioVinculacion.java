package es.dam.controlparental.service;

import es.dam.controlparental.dao.MenorDao;
import es.dam.controlparental.dto.RespuestaCodigoVinculacionDto;
import es.dam.controlparental.dto.RespuestaRevocarDispositivoDto;
import es.dam.controlparental.dto.RespuestaVinculacionDispositivoDto;
import es.dam.controlparental.entidad.CodigoVinculacionEntidad;
import es.dam.controlparental.entidad.DispositivoEntidad;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.repositorio.CodigoVinculacionRepositorio;
import es.dam.controlparental.repositorio.DispositivoRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.security.GeneralSecurityException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestiona códigos de un solo uso y credenciales revocables de dispositivos. */
@Service
public class ServicioVinculacion {
    private static final char[] ALFABETO_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final int LONGITUD_CODIGO = 12;

    private final CodigoVinculacionRepositorio codigos;
    private final DispositivoRepositorio dispositivos;
    private final MenorDao menores;
    private final ContextoSeguridadFamilia contexto;
    private final ProveedorReloj reloj;
    private final SecureRandom aleatorio;
    private final SecretKeySpec claveHmac;
    private final long expiracionCodigoMinutos;
    private final long expiracionTokenDias;

    public ServicioVinculacion(
            CodigoVinculacionRepositorio codigos,
            DispositivoRepositorio dispositivos,
            MenorDao menores,
            ContextoSeguridadFamilia contexto,
            ProveedorReloj reloj,
            SecureRandom aleatorio,
            @Value("${seguridad.vinculacion.clave-hmac}") String secretoHmac,
            @Value("${seguridad.vinculacion.expiracion-codigo-minutos:5}") long expiracionCodigoMinutos,
            @Value("${seguridad.dispositivo.expiracion-token-dias:180}") long expiracionTokenDias) {
        byte[] secreto = secretoHmac.getBytes(StandardCharsets.UTF_8);
        if (secreto.length < 32) {
            throw new IllegalArgumentException("VINCULACION_HMAC_SECRET debe tener al menos 32 bytes");
        }
        if (expiracionCodigoMinutos <= 0 || expiracionTokenDias <= 0) {
            throw new IllegalArgumentException("Las expiraciones deben ser positivas");
        }
        this.codigos = codigos;
        this.dispositivos = dispositivos;
        this.menores = menores;
        this.contexto = contexto;
        this.reloj = reloj;
        this.aleatorio = aleatorio;
        this.claveHmac = new SecretKeySpec(secreto, "HmacSHA256");
        this.expiracionCodigoMinutos = expiracionCodigoMinutos;
        this.expiracionTokenDias = expiracionTokenDias;
    }

    @Transactional
    public RespuestaCodigoVinculacionDto generarCodigoUnSoloUso(Long idMenor) {
        Long idFamilia = contexto.exigirTutor();
        var menor = menores.buscarPorId(idMenor)
                .orElseThrow(() -> new NoEncontradoException("Menor no encontrado"));
        if (!idFamilia.equals(menor.getIdTutor())) {
            throw new AccessDeniedException("El menor no pertenece a la familia autenticada");
        }

        String codigo = generarCodigo();
        var ahora = reloj.ahora();
        codigos.expirarCodigosAnteriores(idFamilia, idMenor, ahora);
        var expiraEn = ahora.plusMinutes(expiracionCodigoMinutos);
        codigos.save(new CodigoVinculacionEntidad(
                idFamilia, idMenor, calcularHmac(codigo), expiraEn));
        return new RespuestaCodigoVinculacionDto(codigo, expiraEn);
    }

    @Transactional
    public RespuestaVinculacionDispositivoDto reclamarCodigoVinculacion(
            String codigo, String identificadorDispositivo) {
        var ahora = reloj.ahora();
        CodigoVinculacionEntidad codigoVinculacion = codigos
                .bloquearCodigoVigenteNoUsado(calcularHmac(codigo), ahora)
                .orElseThrow(() -> new ConflictoException("Código inválido, expirado o ya utilizado"));

        DispositivoEntidad dispositivoExistente = dispositivos.findByIdentificador(identificadorDispositivo)
                .orElse(null);
        if (dispositivoExistente != null
                && (!dispositivoExistente.getIdFamilia().equals(codigoVinculacion.getIdFamilia())
                || !dispositivoExistente.getIdMenor().equals(codigoVinculacion.getIdMenor()))) {
            throw new ConflictoException("El dispositivo ya está vinculado a otro perfil");
        }

        DispositivoEntidad dispositivo = dispositivos.findByIdFamiliaAndIdMenor(
                        codigoVinculacion.getIdFamilia(), codigoVinculacion.getIdMenor())
                .orElseGet(() -> new DispositivoEntidad(
                        codigoVinculacion.getIdFamilia(),
                        codigoVinculacion.getIdMenor(),
                        identificadorDispositivo));
        if (dispositivo.getTokenHash() != null
                && dispositivo.getRevocadoEn() == null
                && dispositivo.getTokenExpiraEn() != null
                && dispositivo.getTokenExpiraEn().isAfter(ahora)) {
            throw new ConflictoException("El perfil ya tiene un dispositivo activo");
        }

        String token = generarTokenDispositivo();
        var tokenExpiraEn = ahora.plusDays(expiracionTokenDias);
        dispositivo.setIdentificador(identificadorDispositivo);
        dispositivo.setTokenHash(hashSha256(token));
        dispositivo.setTokenExpiraEn(tokenExpiraEn);
        dispositivo.setRevocadoEn(null);
        dispositivo = dispositivos.save(dispositivo);

        codigoVinculacion.setUsadoEn(ahora);
        codigos.save(codigoVinculacion);
        return new RespuestaVinculacionDispositivoDto(
                dispositivo.getId(), dispositivo.getIdMenor(), token, tokenExpiraEn);
    }

    @Transactional
    public RespuestaRevocarDispositivoDto revocarDispositivo(Long idDispositivo) {
        Long idFamilia = contexto.exigirTutor();
        DispositivoEntidad dispositivo = dispositivos.findByIdAndIdFamilia(idDispositivo, idFamilia)
                .orElseThrow(() -> new NoEncontradoException("Dispositivo no encontrado"));
        if (dispositivo.getRevocadoEn() == null) {
            dispositivo.setRevocadoEn(reloj.ahora());
            dispositivos.save(dispositivo);
        }
        return new RespuestaRevocarDispositivoDto(dispositivo.getId(), dispositivo.getRevocadoEn());
    }

    private String generarCodigo() {
        char[] caracteres = new char[LONGITUD_CODIGO];
        for (int indice = 0; indice < caracteres.length; indice++) {
            caracteres[indice] = ALFABETO_CODIGO[aleatorio.nextInt(ALFABETO_CODIGO.length)];
        }
        return new String(caracteres);
    }

    private String generarTokenDispositivo() {
        byte[] secreto = new byte[32];
        aleatorio.nextBytes(secreto);
        return "dvc_" + Base64.getUrlEncoder().withoutPadding().encodeToString(secreto);
    }

    private String calcularHmac(String codigo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(claveHmac);
            return HexFormat.of().formatHex(mac.doFinal(codigo.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo proteger el código de vinculación", e);
        }
    }

    private String hashSha256(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }
}
