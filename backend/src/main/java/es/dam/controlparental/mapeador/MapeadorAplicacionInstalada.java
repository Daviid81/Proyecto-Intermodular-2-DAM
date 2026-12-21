package es.dam.controlparental.mapeador;

import es.dam.controlparental.dto.AplicacionInstaladaDto;
import es.dam.controlparental.entidad.AplicacionInstaladaEntidad;
import org.springframework.stereotype.Component;

/** Conversión explícita del inventario de aplicaciones a su contrato HTTP. */
@Component
public class MapeadorAplicacionInstalada {
    public AplicacionInstaladaDto aDto(AplicacionInstaladaEntidad entidad) {
        return new AplicacionInstaladaDto(
                entidad.getNombre(), entidad.getPaquete(), entidad.isBloqueada());
    }
}
