package com.unla.epicentrogourmet.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado de dar de baja o reactivar a un empleado")
public record EstadoEmpleadoDTO(
        @Schema(description = "ID del empleado", example = "1") int id,
        @Schema(description = "Apellido y nombre", example = "Pérez, Juan") String empleado,
        @Schema(description = "true si el empleado quedó dado de baja", example = "true") boolean baja,
        @Schema(description = "Detalle de lo realizado",
                example = "El empleado fue dado de baja y ya no puede iniciar sesión.") String mensaje) {
}
