package com.unla.epicentrogourmet.services.implementation;

import com.unla.epicentrogourmet.dto.FiltroPersonalDTO;
import com.unla.epicentrogourmet.dto.PersonalResponseDTO;
import com.unla.epicentrogourmet.repositories.IPersonalRepository;
import com.unla.epicentrogourmet.repositories.specification.PersonalSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConsultaPersonalService {

    private final IPersonalRepository personal;
    private final UnidadPersonalService unidades;

    public ConsultaPersonalService(IPersonalRepository personal, UnidadPersonalService unidades) {
        this.personal = personal;
        this.unidades = unidades;
    }

    @Transactional(readOnly = true)
    public List<PersonalResponseDTO> filtrar(String username, FiltroPersonalDTO filtros) {
        var unidadesPermitidas = unidades.resolverUnidades(username, filtros.unidadId());
        if (filtros.dni() != null && filtros.dni() <= 0) {
            throw new IllegalArgumentException("El DNI debe ser positivo.");
        }
        if (filtros.fechaIngresoDesde() != null && filtros.fechaIngresoHasta() != null
                && filtros.fechaIngresoDesde().isAfter(filtros.fechaIngresoHasta())) {
            throw new IllegalArgumentException("La fecha de ingreso desde no puede superar a la fecha hasta.");
        }
        return personal.findAll(PersonalSpecifications.deUnidades(unidadesPermitidas, filtros),
                        Sort.by("apellido", "nombre", "id"))
                .stream().map(PersonalResponseDTO::desde).toList();
    }
}
