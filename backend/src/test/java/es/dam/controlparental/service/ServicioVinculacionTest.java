package es.dam.controlparental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import es.dam.controlparental.entidad.CodigoVinculacionEntidad;
import es.dam.controlparental.entidad.DispositivoEntidad;
import es.dam.controlparental.exception.ConflictoException;
import es.dam.controlparental.repositorio.CodigoVinculacionRepositorio;
import es.dam.controlparental.repositorio.DispositivoRepositorio;
import es.dam.controlparental.seguridad.ContextoSeguridadFamilia;
import es.dam.controlparental.tiempo.ProveedorReloj;
import java.time.LocalDateTime;
import java.util.Optional;
import java.security.SecureRandom;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

class ServicioVinculacionTest {
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 21, 12, 0);

    @Test
    void reclamarConsumeCodigoYEntregaTokenNoAlmacenadoEnClaro() {
        CodigoVinculacionRepositorio codigos = mock(CodigoVinculacionRepositorio.class);
        DispositivoRepositorio dispositivos = mock(DispositivoRepositorio.class);
        var menores = mock(es.dam.controlparental.dao.MenorDao.class);
        var contexto = mock(ContextoSeguridadFamilia.class);
        var codigo = new CodigoVinculacionEntidad(7L, 12L, "hash", AHORA.plusMinutes(5));
        when(codigos.bloquearCodigoVigenteNoUsado(anyString(), any(LocalDateTime.class)))
                .thenReturn(Optional.of(codigo));
        when(dispositivos.findByIdentificador("movil-12")).thenReturn(Optional.empty());
        when(dispositivos.findByIdFamiliaAndIdMenor(7L, 12L)).thenReturn(Optional.empty());
        when(dispositivos.save(any(DispositivoEntidad.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ServicioVinculacion servicio = servicio(codigos, dispositivos, menores, contexto);
        var respuesta = servicio.reclamarCodigoVinculacion("ABCD2345EFGH", "movil-12");

        ArgumentCaptor<DispositivoEntidad> dispositivoGuardado =
                ArgumentCaptor.forClass(DispositivoEntidad.class);
        ArgumentCaptor<String> hashCodigo = ArgumentCaptor.forClass(String.class);
        verify(dispositivos).save(dispositivoGuardado.capture());
        assertTrue(respuesta.tokenDispositivo().startsWith("dvc_"));
        assertNotEquals(respuesta.tokenDispositivo(), dispositivoGuardado.getValue().getTokenHash());
        assertEquals(64, dispositivoGuardado.getValue().getTokenHash().length());
        assertEquals(AHORA, codigo.getUsadoEn());
        verify(codigos).bloquearCodigoVigenteNoUsado(hashCodigo.capture(), ArgumentMatchers.eq(AHORA));
        assertNotEquals("ABCD2345EFGH", hashCodigo.getValue());
        assertEquals(64, hashCodigo.getValue().length());
    }

    @Test
    void codigoNoEncontradoNoCreaNiVinculaDispositivo() {
        CodigoVinculacionRepositorio codigos = mock(CodigoVinculacionRepositorio.class);
        DispositivoRepositorio dispositivos = mock(DispositivoRepositorio.class);
        var menores = mock(es.dam.controlparental.dao.MenorDao.class);
        var contexto = mock(ContextoSeguridadFamilia.class);
        when(codigos.bloquearCodigoVigenteNoUsado(anyString(), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        ServicioVinculacion servicio = servicio(codigos, dispositivos, menores, contexto);

        assertThrows(ConflictoException.class,
                () -> servicio.reclamarCodigoVinculacion("ABCD2345EFGH", "movil-12"));
        verifyNoInteractions(dispositivos);
    }

    private ServicioVinculacion servicio(
            CodigoVinculacionRepositorio codigos,
            DispositivoRepositorio dispositivos,
            es.dam.controlparental.dao.MenorDao menores,
            ContextoSeguridadFamilia contexto) {
        return new ServicioVinculacion(
                codigos,
                dispositivos,
                menores,
                contexto,
                () -> AHORA,
                new SecureRandom(),
                "0123456789abcdef0123456789abcdef",
                5,
                180);
    }
}
