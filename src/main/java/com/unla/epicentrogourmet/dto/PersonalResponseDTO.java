package com.unla.epicentrogourmet.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.unla.epicentrogourmet.entities.*;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PersonalResponseDTO(int id, TipoEmpleado tipoEmpleado, String nombre, String apellido,
                                  int dni, LocalDate fechaIngreso, boolean baja, Turno turno,
                                  CategoriaCocina categoria, String especialidad) {

    public static PersonalResponseDTO desde(Personal personal) {
        if (personal instanceof Cajero cajero) {
            return new PersonalResponseDTO(personal.getId(), TipoEmpleado.CAJERO, personal.getNombre(),
                    personal.getApellido(), personal.getDni(), personal.getFechaIngreso(), personal.isBaja(),
                    cajero.getTurno(), null, null);
        }
        EmpleadoCocina cocina = (EmpleadoCocina) personal;
        return new PersonalResponseDTO(personal.getId(), TipoEmpleado.COCINA, personal.getNombre(),
                personal.getApellido(), personal.getDni(), personal.getFechaIngreso(), personal.isBaja(),
                null, cocina.getCategoria(), cocina.getEspecialidad());
    }
}
