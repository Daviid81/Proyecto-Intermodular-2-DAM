package es.dam.controlparental.service;

import es.dam.controlparental.entidad.FamiliaEntidad;
import es.dam.controlparental.repositorio.FamiliaRepositorio;
import es.dam.controlparental.seguridad.IdentidadVerificada;
import es.dam.controlparental.seguridad.VerificadorIdentidadFirebase;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Asocia una identidad Firebase verificada a una familia existente. */
@Service
public class ServicioIdentidadTutor {
    private final VerificadorIdentidadFirebase verificador;
    private final FamiliaRepositorio familias;

    public ServicioIdentidadTutor(
            VerificadorIdentidadFirebase verificador, FamiliaRepositorio familias) {
        this.verificador = verificador;
        this.familias = familias;
    }

    @Transactional
    public FamiliaEntidad autenticar(String idToken) {
        IdentidadVerificada identidad = verificador.verificar(idToken);
        return resolverFamilia(identidad);
    }

    @Transactional
    public FamiliaEntidad autenticar(IdentidadVerificada identidad) {
        return resolverFamilia(identidad);
    }

    private FamiliaEntidad resolverFamilia(IdentidadVerificada identidad) {
        return familias.findByFirebaseUid(identidad.uid())
                .map(familia -> {
                    if (!familia.getEmail().equalsIgnoreCase(identidad.email())) {
                        throw new BadCredentialsException("El correo verificado no coincide con la familia");
                    }
                    return familia;
                })
                .orElseGet(() -> asociarIdentidadNueva(identidad));
    }

    private FamiliaEntidad asociarIdentidadNueva(IdentidadVerificada identidad) {
        FamiliaEntidad familia = familias.bloquearPorEmail(identidad.email())
                .orElseThrow(() -> new BadCredentialsException(
                        "No existe una familia registrada para el correo verificado"));
        if (familia.getFirebaseUid() != null && !familia.getFirebaseUid().equals(identidad.uid())) {
            throw new BadCredentialsException("La familia ya está asociada a otra identidad Firebase");
        }
        familia.setFirebaseUid(identidad.uid());
        return familias.save(familia);
    }
}
