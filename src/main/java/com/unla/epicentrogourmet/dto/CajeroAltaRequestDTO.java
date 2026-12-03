package com.unla.epicentrogourmet.dto;

import com.unla.epicentrogourmet.entities.Turno;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CajeroAltaRequestDTO extends PersonalAltaRequestDTO {

    public enum TurnoAlta { MANANA, NOCHE }

    @NotNull
    private TurnoAlta turno;

    @Override
    @Schema(implementation = String.class, allowableValues = "CAJERO", requiredMode = Schema.RequiredMode.REQUIRED)
    public TipoEmpleado getTipoEmpleado() {
        return TipoEmpleado.CAJERO;
    }

    @Override
    protected void completarTipo(AltaPersonalForm form) {
        form.setTurno(Turno.valueOf(turno.name()));
    }
}
