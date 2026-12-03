package com.unla.epicentrogourmet.dto;

import com.unla.epicentrogourmet.entities.CategoriaCocina;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmpleadoCocinaAltaRequestDTO extends PersonalAltaRequestDTO {

    @NotNull
    private CategoriaCocina categoria;
    @NotBlank @Size(max = 100)
    private String especialidad;

    @Override
    @Schema(implementation = String.class, allowableValues = "COCINA", requiredMode = Schema.RequiredMode.REQUIRED)
    public TipoEmpleado getTipoEmpleado() {
        return TipoEmpleado.COCINA;
    }

    @Override
    protected void completarTipo(AltaPersonalForm form) {
        form.setCategoria(categoria);
        form.setEspecialidad(especialidad);
    }
}
