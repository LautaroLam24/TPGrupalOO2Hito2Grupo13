package com.unla.epicentrogourmet.services.implementation;

import com.unla.epicentrogourmet.entities.RoleName;
import com.unla.epicentrogourmet.entities.UnidadDeVenta;
import com.unla.epicentrogourmet.repositories.IUnidadDeVentaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.util.List;
import com.unla.epicentrogourmet.exceptions.UnidadPersonalNoEncontradaException;

@Service
public class UnidadPersonalService {

    private final IUnidadDeVentaRepository unidades;

    private final PersonalDemoService demo;

    public UnidadPersonalService(IUnidadDeVentaRepository unidades, PersonalDemoService demo) {
        this.demo = demo;
        this.unidades = unidades;
    }

    public List<Integer> resolverUnidades(String username, Integer unidadId) {
        if (unidadId != null) {
            if (unidadId <= 0) {
                throw new IllegalArgumentException("unidadId debe ser positivo.");
            }
            if (!unidades.existsById(unidadId)) {
                throw new UnidadPersonalNoEncontradaException();
            }
        }
        List<Integer> permitidas = demo.habilitada()
                ? demo.unidadesPermitidas() : List.of(exigirUnidadPropia(username).getId());
        if (unidadId == null) {
            return permitidas;
        }
        if (!permitidas.contains(unidadId)) {
            throw new AccessDeniedException("La unidad seleccionada está fuera del alcance autorizado.");
        }
        return List.of(unidadId);
    }

    public UnidadDeVenta exigirUnidadParaAlta(String username, Integer unidadId, String email) {
        if (unidadId == null) {
            throw new IllegalArgumentException("unidadId es obligatorio.");
        }
        resolverUnidades(username, unidadId);
        if (demo.habilitada() && (email == null
                || !email.trim().toLowerCase(java.util.Locale.ROOT).endsWith("@example.test"))) {
            throw new IllegalArgumentException("La demo requiere un correo @example.test.");
        }
        return unidades.findById(unidadId).orElseThrow(UnidadPersonalNoEncontradaException::new);
    }

    public UnidadDeVenta exigirUnidadPropia(String username) {
        var coincidencias = unidades.findByResponsableUsername(username);
        if (coincidencias.isEmpty()) {
            throw new AccessDeniedException("El responsable no tiene una unidad asignada.");
        }
        if (coincidencias.size() != 1) {
            throw new IllegalStateException("Asignación inconsistente de unidades para el responsable.");
        }
        UnidadDeVenta unidad = coincidencias.get(0);
        var responsable = unidad.getResponsable();
        if (!responsable.isEnabled() || responsable.getRole().getRole() != RoleName.ROLE_RESPONSABLE) {
            throw new AccessDeniedException("La cuenta no está autorizada para gestionar personal.");
        }
        return unidad;
    }
}
