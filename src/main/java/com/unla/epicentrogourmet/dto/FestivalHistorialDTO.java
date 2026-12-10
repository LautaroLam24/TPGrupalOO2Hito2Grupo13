package com.unla.epicentrogourmet.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Festival en el que participó (o participará) la unidad de un empleado")
public record FestivalHistorialDTO(
        @Schema(description = "Nombre del festival", example = "Festival de la Pizza") String festival,
        @Schema(description = "Unidad de venta del empleado", example = "Ruedas de Fuego") String unidad,
        @Schema(description = "Fecha de inicio", type = "string", format = "date", example = "2026-03-01")
        LocalDate fechaInicio,
        @Schema(description = "Fecha de fin", type = "string", format = "date", example = "2026-03-20")
        LocalDate fechaFin,
        @Schema(description = "Estado del festival respecto de hoy", example = "FINALIZADO")
        EstadoFestival estado) {
}
