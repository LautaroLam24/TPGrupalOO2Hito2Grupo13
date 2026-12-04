package com.unla.epicentrogourmet.dto;

import com.unla.epicentrogourmet.entities.CategoriaCocina;
import com.unla.epicentrogourmet.entities.Turno;

import java.time.LocalDate;

public record FiltroPersonalDTO(Integer unidadId, String apellido, Integer dni, TipoEmpleado tipoEmpleado,
                                LocalDate fechaIngresoDesde, LocalDate fechaIngresoHasta,
                                Turno turno, CategoriaCocina categoria, Boolean baja) {
}
