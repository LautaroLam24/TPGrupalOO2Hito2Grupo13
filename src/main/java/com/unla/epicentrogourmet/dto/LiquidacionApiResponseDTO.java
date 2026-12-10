
package com.unla.epicentrogourmet.dto;

import com.unla.epicentrogourmet.entities.LiquidacionHaberes;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Información de una liquidación de haberes")
public record LiquidacionApiResponseDTO(
        Long id,
        Integer empleadoId,
        String empleado,
        Integer festivalId,
        String festival,
        String periodo,
        int diasTrabajados,
        float sueldoBase,
        float adicionales,
        float factor,
        float sueldoTotal,
        LocalDateTime fechaEnvio
) {

    public static LiquidacionApiResponseDTO desde(LiquidacionHaberes liquidacion) {
        return new LiquidacionApiResponseDTO(
                liquidacion.getId(),
                liquidacion.getPersonal().getId(),
                liquidacion.getPersonal().getNombre() + " " + liquidacion.getPersonal().getApellido(),
                liquidacion.getFestival().getId(),
                liquidacion.getFestival().getNombre(),
                liquidacion.getPeriodo(),
                liquidacion.getDiasTrabajados(),
                liquidacion.getSueldoBase(),
                liquidacion.getAdicionales(),
                liquidacion.getFactor(),
                liquidacion.getSueldoTotal(),
                liquidacion.getFechaEnvio()
        );
    }
}
