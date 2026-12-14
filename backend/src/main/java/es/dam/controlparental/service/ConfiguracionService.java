package es.dam.controlparental.service;

import es.dam.controlparental.dao.ConfiguracionDao;
import es.dam.controlparental.dao.MenorDao;
import es.dam.controlparental.dto.ConfiguracionLimitesDto;
import es.dam.controlparental.dto.ConfiguracionLimitesRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionModalidadDto;
import es.dam.controlparental.dto.ConfiguracionModalidadRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionOrigenDto;
import es.dam.controlparental.dto.ConfiguracionOrigenRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionRespuestaDto;
import es.dam.controlparental.dto.ConfiguracionTiempoUsoDto;
import es.dam.controlparental.dto.ConfiguracionTiempoUsoRespuestaDto;
import es.dam.controlparental.exception.NoEncontradoException;
import es.dam.controlparental.exception.SolicitudInvalidaException;
import es.dam.controlparental.model.Configuracion;
import es.dam.controlparental.model.Menor;
import org.springframework.stereotype.Service;

@Service
public class ConfiguracionService {
    private final ConfiguracionDao configuracionDao;
    private final MenorDao menorDao;

    public ConfiguracionService(ConfiguracionDao configuracionDao, MenorDao menorDao) {
        this.configuracionDao = configuracionDao;
        this.menorDao = menorDao;
    }

    public ConfiguracionRespuestaDto obtener(long idTutor, long idMenor) {
        Configuracion c = prepararYLeer(idTutor, idMenor);
        return new ConfiguracionRespuestaDto(c.getIdMenor(), c.getTiempoSemana(), c.getTiempoFinde(),
                c.getMaxGanadosSemana(), c.getMaxGanadosFinde(), c.getMinutosAcierto(),
                c.getModoCuestionario(), c.getNumPreguntas(), c.getOrigenPreguntas());
    }

    public ConfiguracionTiempoUsoRespuestaDto obtenerTiempoUso(long idTutor, long idMenor) {
        return aTiempoUso(prepararYLeer(idTutor, idMenor));
    }

    public ConfiguracionTiempoUsoRespuestaDto guardarTiempoUso(long idTutor, long idMenor,
                                                               ConfiguracionTiempoUsoDto datos) {
        validarIds(idTutor, idMenor);
        if (datos == null) {
            throw new SolicitudInvalidaException("Faltan los datos del tiempo de uso");
        }
        int semana = validarNoNegativo(datos.tiempoSemana(), "El tiempo entre semana");
        int finde = validarNoNegativo(datos.tiempoFinde(), "El tiempo del fin de semana");

        prepararConfiguracion(idTutor, idMenor);
        if (configuracionDao.actualizarTiempoUso(idMenor, semana, finde) == 0) {
            throw menorNoEncontrado();
        }
        return aTiempoUso(leer(idMenor));
    }

    public ConfiguracionOrigenRespuestaDto obtenerOrigen(long idTutor, long idMenor) {
        return aOrigen(prepararYLeer(idTutor, idMenor));
    }

    public ConfiguracionOrigenRespuestaDto guardarOrigen(long idTutor, long idMenor, ConfiguracionOrigenDto datos) {
        validarIds(idTutor, idMenor);
        if (datos == null) {
            throw new SolicitudInvalidaException("Faltan los datos del origen de las preguntas");
        }
        if (datos.origen() == null) {
            throw new SolicitudInvalidaException("El origen de las preguntas es obligatorio");
        }

        prepararConfiguracion(idTutor, idMenor);
        if (configuracionDao.actualizarOrigen(idMenor, datos.origen()) == 0) {
            throw menorNoEncontrado();
        }
        return aOrigen(leer(idMenor));
    }

    public ConfiguracionModalidadRespuestaDto obtenerModalidad(long idTutor, long idMenor) {
        return aModalidad(prepararYLeer(idTutor, idMenor));
    }

    public ConfiguracionModalidadRespuestaDto guardarModalidad(long idTutor, long idMenor,
                                                               ConfiguracionModalidadDto datos) {
        validarIds(idTutor, idMenor);
        if (datos == null) {
            throw new SolicitudInvalidaException("Faltan los datos de la modalidad del cuestionario");
        }
        int minutos = validarPositivo(datos.minutosAcierto(), "El número de minutos por acierto");
        if (datos.modoCuestionario() == null) {
            throw new SolicitudInvalidaException("El modo del cuestionario es obligatorio");
        }

        prepararConfiguracion(idTutor, idMenor);
        if (configuracionDao.actualizarModalidad(idMenor, minutos, datos.modoCuestionario()) == 0) {
            throw menorNoEncontrado();
        }
        return aModalidad(leer(idMenor));
    }

    public ConfiguracionLimitesRespuestaDto obtenerLimites(long idTutor, long idMenor) {
        return aLimites(prepararYLeer(idTutor, idMenor));
    }

    public ConfiguracionLimitesRespuestaDto guardarLimites(long idTutor, long idMenor,
                                                           ConfiguracionLimitesDto datos) {
        validarIds(idTutor, idMenor);
        if (datos == null) {
            throw new SolicitudInvalidaException("Faltan los datos de los límites");
        }
        int maxSemana = validarNoNegativo(datos.maxGanadosSemana(), "El máximo de minutos ganados entre semana");
        int maxFinde = validarNoNegativo(datos.maxGanadosFinde(), "El máximo de minutos ganados el fin de semana");
        int preguntas = validarPositivo(datos.numPreguntas(), "El número de preguntas");

        prepararConfiguracion(idTutor, idMenor);
        if (configuracionDao.actualizarLimites(idMenor, maxSemana, maxFinde, preguntas) == 0) {
            throw menorNoEncontrado();
        }
        return aLimites(leer(idMenor));
    }

    // Valida los ids, prepara la configuración y la lee de la base de datos.
    private Configuracion prepararYLeer(long idTutor, long idMenor) {
        validarIds(idTutor, idMenor);
        prepararConfiguracion(idTutor, idMenor);
        return leer(idMenor);
    }

    // Solo lee la configuración, sin volver a comprobar el menor ni crear la fila.
    private Configuracion leer(long idMenor) {
        return configuracionDao.buscarPorMenor(idMenor).orElseThrow(this::menorNoEncontrado);
    }

    private ConfiguracionTiempoUsoRespuestaDto aTiempoUso(Configuracion c) {
        return new ConfiguracionTiempoUsoRespuestaDto(c.getIdMenor(), c.getTiempoSemana(), c.getTiempoFinde());
    }

    private ConfiguracionOrigenRespuestaDto aOrigen(Configuracion c) {
        return new ConfiguracionOrigenRespuestaDto(c.getIdMenor(), c.getOrigenPreguntas());
    }

    private ConfiguracionModalidadRespuestaDto aModalidad(Configuracion c) {
        return new ConfiguracionModalidadRespuestaDto(c.getIdMenor(), c.getMinutosAcierto(),
                c.getModoCuestionario());
    }

    private ConfiguracionLimitesRespuestaDto aLimites(Configuracion c) {
        return new ConfiguracionLimitesRespuestaDto(c.getIdMenor(), c.getMaxGanadosSemana(),
                c.getMaxGanadosFinde(), c.getNumPreguntas());
    }

    // Comprueba que el menor es del tutor y crea su configuración por defecto si todavía no existe.
    private void prepararConfiguracion(long idTutor, long idMenor) {
        Menor menor = menorDao.buscarPorId(idMenor).orElseThrow(this::menorNoEncontrado);
        if (menor.getIdTutor() == null || menor.getIdTutor() != idTutor) {
            throw menorNoEncontrado();
        }
        configuracionDao.crearPorDefecto(idMenor);
    }

    private void validarIds(long idTutor, long idMenor) {
        if (idTutor <= 0) {
            throw new SolicitudInvalidaException("El identificador del tutor no es válido");
        }
        if (idMenor <= 0) {
            throw new SolicitudInvalidaException("El identificador del menor no es válido");
        }
    }

    // El valor es obligatorio y no puede ser negativo.
    private int validarNoNegativo(Integer valor, String nombre) {
        if (valor == null) {
            throw new SolicitudInvalidaException(nombre + " es obligatorio");
        }
        if (valor < 0) {
            throw new SolicitudInvalidaException(nombre + " no puede ser negativo");
        }
        return valor;
    }

    // El valor es obligatorio y tiene que ser mayor que cero.
    private int validarPositivo(Integer valor, String nombre) {
        if (valor == null) {
            throw new SolicitudInvalidaException(nombre + " es obligatorio");
        }
        if (valor <= 0) {
            throw new SolicitudInvalidaException(nombre + " debe ser mayor que cero");
        }
        return valor;
    }

    private NoEncontradoException menorNoEncontrado() {
        return new NoEncontradoException("Menor no encontrado");
    }
}
