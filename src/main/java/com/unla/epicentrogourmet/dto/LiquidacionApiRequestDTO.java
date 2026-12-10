
package com.unla.epicentrogourmet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos necesarios para generar una liquidación")
public record LiquidacionApiRequestDTO(

        @Schema(
                description = "ID del empleado de la unidad del responsable autenticado",
                example = "1"
        )
        @NotNull
        @Positive
        Integer empleadoId,

        @Schema(
                description = "ID del festival en el que participa la unidad",
                example = "2"
        )
        @NotNull
        @Positive
        Integer festivalId,

        @Schema(
                description = "Período a liquidar, formato yyyy-MM",
                example = "2026-10"
        )
        @NotBlank
        @Pattern(
                regexp = "^\\d{4}-(0[1-9]|1[0-2])$",
                message = "debe tener formato yyyy-MM"
        )
        String periodo
) {
}
