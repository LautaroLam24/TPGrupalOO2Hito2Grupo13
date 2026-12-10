package com.unla.epicentrogourmet.controllers.api;

import com.unla.epicentrogourmet.dto.ErrorResponseDTO;
import com.unla.epicentrogourmet.dto.EstadoEmpleadoDTO;
import com.unla.epicentrogourmet.dto.EstadoFestival;
import com.unla.epicentrogourmet.dto.FestivalHistorialDTO;
import com.unla.epicentrogourmet.services.implementation.EmpleadoApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/empleados")
@Tag(name = "Empleados", description = "Historial de festivales de un empleado y gestión de su baja")
public class EmpleadoRestController {

    private final EmpleadoApiService empleadoApiService;

    public EmpleadoRestController(EmpleadoApiService empleadoApiService) {
        this.empleadoApiService = empleadoApiService;
    }

    @GetMapping(value = "/{id}/festivales", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Historial de festivales de un empleado",
            description = "Devuelve los festivales de la unidad a la que pertenece el empleado, del más reciente "
                    + "al más antiguo. Todos los filtros son opcionales y combinables: nombre del festival, "
                    + "estado y rango de fechas desde/hasta. Un empleado sin unidad devuelve una lista vacía.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de festivales (puede estar vacía)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = FestivalHistorialDTO.class)))),
            @ApiResponse(responseCode = "400", description = "Filtro inválido (estado inexistente, fecha mal escrita "
                    + "o 'desde' posterior a 'hasta')",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = "{\"error\": \"El parámetro 'estado' tiene un valor "
                                    + "inválido: 'TERMINADO'. Valores posibles: [EN_CURSO, PROXIMO, FINALIZADO].\"}"))),
            @ApiResponse(responseCode = "404", description = "No existe el empleado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = "{\"error\": \"No existe un empleado con ID 9999.\"}")))
    })
    public ResponseEntity<List<FestivalHistorialDTO>> historialFestivales(
            @Parameter(description = "ID del empleado", example = "1")
            @PathVariable int id,
            @Parameter(description = "Parte del nombre del festival (ignora mayúsculas y tildes)", example = "pizza")
            @RequestParam(required = false) String festival,
            @Parameter(description = "Estado del festival: EN_CURSO, PROXIMO o FINALIZADO", example = "FINALIZADO")
            @RequestParam(required = false) EstadoFestival estado,
            @Parameter(description = "Fecha desde (yyyy-MM-dd)", example = "2026-01-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha hasta (yyyy-MM-dd)", example = "2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(empleadoApiService.historialFestivales(id, festival, estado, desde, hasta));
    }

    @PostMapping(value = "/{id}/baja", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Dar de baja a un empleado",
            description = "Baja lógica: el empleado queda marcado como baja y su usuario se deshabilita, por lo que "
                    + "ya no puede iniciar sesión. No se borra ningún dato. Se revierte con la reactivación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empleado dado de baja",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EstadoEmpleadoDTO.class))),
            @ApiResponse(responseCode = "404", description = "No existe el empleado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = "{\"error\": \"No existe un empleado con ID 9999.\"}"))),
            @ApiResponse(responseCode = "409", description = "El empleado ya estaba dado de baja",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = "{\"error\": \"El empleado ya está dado de baja.\"}")))
    })
    public ResponseEntity<EstadoEmpleadoDTO> darDeBaja(
            @Parameter(description = "ID del empleado", example = "1") @PathVariable int id) {
        return ResponseEntity.ok(empleadoApiService.darDeBaja(id));
    }

    @PostMapping(value = "/{id}/reactivacion", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Reactivar a un empleado",
            description = "Revierte la baja lógica: el empleado vuelve a estar activo y su usuario se habilita.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empleado reactivado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EstadoEmpleadoDTO.class))),
            @ApiResponse(responseCode = "404", description = "No existe el empleado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = "{\"error\": \"No existe un empleado con ID 9999.\"}"))),
            @ApiResponse(responseCode = "409", description = "El empleado ya estaba activo",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = "{\"error\": \"El empleado ya está activo.\"}")))
    })
    public ResponseEntity<EstadoEmpleadoDTO> reactivar(
            @Parameter(description = "ID del empleado", example = "1") @PathVariable int id) {
        return ResponseEntity.ok(empleadoApiService.reactivar(id));
    }
}
