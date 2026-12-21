package es.dam.controlparental.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.dam.controlparental.dao.MenorDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

/** Impide que un tutor consulte o modifique recursos de otra familia por ID. */
@Component
public class InterceptorAutorizacionFamilia implements HandlerInterceptor {
    private final ContextoSeguridadFamilia contexto;
    private final MenorDao menores;
    private final ObjectMapper json;

    public InterceptorAutorizacionFamilia(
            ContextoSeguridadFamilia contexto, MenorDao menores, ObjectMapper json) {
        this.contexto = contexto;
        this.menores = menores;
        this.json = json;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest solicitud, HttpServletResponse respuesta, Object manejador) throws IOException {
        String ruta = solicitud.getRequestURI().substring(solicitud.getContextPath().length());
        while (ruta.length() > 1 && ruta.endsWith("/")) {
            ruta = ruta.substring(0, ruta.length() - 1);
        }
        if (ruta.equals("/api/tutores") && "GET".equals(solicitud.getMethod())) {
            EscritorErrorApi.escribir(
                    solicitud, respuesta, json, HttpStatus.FORBIDDEN,
                    "ACCESO_DENEGADO", "No se permite listar familias");
            return false;
        }

        Map<String, String> variables = variablesRuta(solicitud);
        String idTutor = variables.get("idTutor");
        if (idTutor == null && ruta.matches("^/api/tutores/[^/]+$")) {
            idTutor = variables.get("id");
        }
        if (idTutor != null) {
            Long familiaAutenticada = contexto.exigirTutor();
            Long familiaSolicitada = numeroPositivo(idTutor, solicitud, respuesta);
            if (familiaSolicitada == null) {
                return false;
            }
            if (!familiaAutenticada.equals(familiaSolicitada)) {
                escribirNoEncontrado(solicitud, respuesta);
                return false;
            }
        }

        String idMenor = variables.get("id");
        if (ruta.matches("^/api/menores/[^/]+$") && idMenor != null) {
            Long familiaAutenticada = contexto.exigirTutor();
            Long menorSolicitado = numeroPositivo(idMenor, solicitud, respuesta);
            if (menorSolicitado == null) {
                return false;
            }
            var menor = menores.buscarPorId(menorSolicitado);
            if (menor.isPresent() && !familiaAutenticada.equals(menor.get().getIdTutor())) {
                escribirNoEncontrado(solicitud, respuesta);
                return false;
            }
        }
        return true;
    }

    private Map<String, String> variablesRuta(HttpServletRequest solicitud) {
        Object variables = solicitud.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (!(variables instanceof Map<?, ?> mapa)) {
            return Map.of();
        }
        Map<String, String> resultado = new HashMap<>();
        mapa.forEach((clave, valor) -> {
            if (clave instanceof String nombre && valor instanceof String contenido) {
                resultado.put(nombre, contenido);
            }
        });
        return resultado;
    }

    private Long numeroPositivo(
            String valor, HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        try {
            long numero = Long.parseLong(valor);
            if (numero > 0) {
                return numero;
            }
        } catch (NumberFormatException e) {
            escribirNoEncontrado(solicitud, respuesta);
            return null;
        }
        escribirNoEncontrado(solicitud, respuesta);
        return null;
    }

    private void escribirNoEncontrado(
            HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        EscritorErrorApi.escribir(
                solicitud, respuesta, json, HttpStatus.NOT_FOUND,
                "NO_ENCONTRADO", "Recurso no encontrado");
    }
}
