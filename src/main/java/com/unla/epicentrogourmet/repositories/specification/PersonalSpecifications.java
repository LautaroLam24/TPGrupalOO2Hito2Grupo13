package com.unla.epicentrogourmet.repositories.specification;

import com.unla.epicentrogourmet.dto.FiltroPersonalDTO;
import com.unla.epicentrogourmet.dto.TipoEmpleado;
import com.unla.epicentrogourmet.entities.Cajero;
import com.unla.epicentrogourmet.entities.EmpleadoCocina;
import com.unla.epicentrogourmet.entities.Personal;
import com.unla.epicentrogourmet.entities.UnidadDeVenta;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Locale;

public final class PersonalSpecifications {

    private PersonalSpecifications() {
    }

    public static Specification<Personal> deUnidades(java.util.List<Integer> unidadIds, FiltroPersonalDTO filtros) {
        return (personal, query, cb) -> {
            var unidadPropia = query.subquery(Integer.class);
            var unidad = unidadPropia.from(UnidadDeVenta.class);
            var miembro = unidad.joinSet("staff");
            unidadPropia.select(cb.literal(1)).where(
                    unidad.get("id").in(unidadIds),
                    cb.equal(miembro.get("id"), personal.get("id")));

            var criterios = new ArrayList<Predicate>();
            criterios.add(cb.exists(unidadPropia));
            if (filtros.apellido() != null && !filtros.apellido().isBlank()) {
                String apellido = filtros.apellido().strip().toLowerCase(Locale.ROOT)
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_");
                criterios.add(cb.like(cb.lower(personal.get("apellido")), "%" + apellido + "%", '!'));
            }
            if (filtros.dni() != null) {
                criterios.add(cb.equal(personal.get("dni"), filtros.dni()));
            }
            if (filtros.fechaIngresoDesde() != null) {
                criterios.add(cb.greaterThanOrEqualTo(personal.get("fechaIngreso"), filtros.fechaIngresoDesde()));
            }
            if (filtros.fechaIngresoHasta() != null) {
                criterios.add(cb.lessThanOrEqualTo(personal.get("fechaIngreso"), filtros.fechaIngresoHasta()));
            }
            if (filtros.baja() != null) {
                criterios.add(cb.equal(personal.get("baja"), filtros.baja()));
            }

            TipoEmpleado tipo = filtros.tipoEmpleado();
            if (filtros.turno() != null && (tipo == TipoEmpleado.COCINA || filtros.categoria() != null)
                    || filtros.categoria() != null && tipo == TipoEmpleado.CAJERO) {
                criterios.add(cb.disjunction());
                return cb.and(criterios.toArray(Predicate[]::new));
            }
            if (tipo == TipoEmpleado.CAJERO || filtros.turno() != null) {
                criterios.add(cb.equal(personal.type(), Cajero.class));
            }
            if (tipo == TipoEmpleado.COCINA || filtros.categoria() != null) {
                criterios.add(cb.equal(personal.type(), EmpleadoCocina.class));
            }
            if (filtros.turno() != null) {
                criterios.add(cb.equal(cb.treat(personal, Cajero.class).get("turno"), filtros.turno()));
            }
            if (filtros.categoria() != null) {
                criterios.add(cb.equal(cb.treat(personal, EmpleadoCocina.class).get("categoria"), filtros.categoria()));
            }
            return cb.and(criterios.toArray(Predicate[]::new));
        };
    }
}
