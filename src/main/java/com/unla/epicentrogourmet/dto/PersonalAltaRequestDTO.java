package com.unla.epicentrogourmet.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "tipoEmpleado")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CajeroAltaRequestDTO.class, name = "CAJERO"),
        @JsonSubTypes.Type(value = EmpleadoCocinaAltaRequestDTO.class, name = "COCINA")
})
public abstract class PersonalAltaRequestDTO {

    /** Esquema de la unión. Separarlo de la clase base evita referencias circulares en OpenAPI. */
    @Schema(name = "AltaPersonal", oneOf = {CajeroAltaRequestDTO.class, EmpleadoCocinaAltaRequestDTO.class},
            discriminatorProperty = "tipoEmpleado",
            discriminatorMapping = {
                    @DiscriminatorMapping(value = "CAJERO", schema = CajeroAltaRequestDTO.class),
                    @DiscriminatorMapping(value = "COCINA", schema = EmpleadoCocinaAltaRequestDTO.class)})
    public static final class EsquemaAlta {
        private EsquemaAlta() {
        }
    }

    @NotNull @Positive
    @Schema(description = "ID de una unidad de venta existente y autorizada", example = "1")
    private Integer unidadId;

    @NotBlank @Size(max = 60)
    private String nombre;
    @NotBlank @Size(max = 60)
    private String apellido;
    @NotNull @Positive
    private Integer dni;
    @NotNull @Past
    private LocalDate fechaNacimiento;
    @NotNull @PastOrPresent
    private LocalDate fechaIngreso;
    @NotBlank @Email @Size(max = 100)
    private String email;

    public final AltaPersonalForm aFormulario() {
        AltaPersonalForm form = new AltaPersonalForm();
        form.setNombre(nombre);
        form.setApellido(apellido);
        form.setDni(dni);
        form.setFechaNacimiento(fechaNacimiento);
        form.setFechaIngreso(fechaIngreso);
        form.setEmail(email);
        form.setTipoEmpleado(getTipoEmpleado().name());
        completarTipo(form);
        return form;
    }

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    public abstract TipoEmpleado getTipoEmpleado();

    protected abstract void completarTipo(AltaPersonalForm form);

    @JsonAnySetter
    public final void rechazarCampoDesconocido(String campo, Object valor) {
        throw new IllegalArgumentException("Campo no permitido en el alta de personal");
    }
}
