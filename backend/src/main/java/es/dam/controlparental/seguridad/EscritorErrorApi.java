package es.dam.controlparental.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.dam.controlparental.dto.ErrorApiDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

/** Escribe la estructura uniforme de error en filtros y componentes servlet. */
public final class EscritorErrorApi {
    private static final Logger LOGGER = LoggerFactory.getLogger(EscritorErrorApi.class);

    private EscritorErrorApi() {
    }

    public static void escribir(
            HttpServletRequest solicitud,
            HttpServletResponse respuesta,
            ObjectMapper json,
            HttpStatus estado,
            String codigo,
            String mensaje) throws IOException {
        ErrorApiDto error = ErrorApiDto.crear(
                estado.value(), codigo, mensaje, solicitud.getRequestURI());
        respuesta.setStatus(estado.value());
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        respuesta.setHeader("X-Trace-Id", error.idTrazabilidad());
        LOGGER.warn("Error API idTrazabilidad={} codigo={} ruta={}",
                error.idTrazabilidad(), codigo, error.ruta());
        json.writeValue(respuesta.getOutputStream(), error);
    }
}
