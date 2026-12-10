
package com.unla.epicentrogourmet.controllers.api;

import com.unla.epicentrogourmet.dto.ErrorResponseDTO;
import com.unla.epicentrogourmet.dto.LiquidacionApiRequestDTO;
import com.unla.epicentrogourmet.dto.LiquidacionApiResponseDTO;
import com.unla.epicentrogourmet.services.implementation.LiquidacionResponsableService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/liquidaciones")
@PreAuthorize("hasRole('RESPONSABLE')")
@Tag(
        name = "Liquidaciones",
        description = "Consulta y registro de liquidaciones de haberes"
)
public class LiquidacionRestController {

    private final LiquidacionResponsableService liquidacionService;

    public LiquidacionRestController(
            LiquidacionResponsableService liquidacionService) {
        this.liquidacionService = liquidacionService;
    }

    // GET: listar liquidaciones con filtros opcionales.
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Listar liquidaciones",
            description = "Devuelve las liquidaciones correspondientes a la unidad "
                    + "del responsable autenticado. Los filtros son opcionales "
                    + "y combinables: empleadoId, festivalId, periodo (yyyy-MM) "
                    + "y enviada. Si no se envían filtros, devuelve todas las "
                    + "liquidaciones de esa unidad."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de liquidaciones (puede estar vacía)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation =
                                                    LiquidacionApiResponseDTO.class
                                    )
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Alguno de los filtros tiene un formato inválido",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ErrorResponseDTO.class
                            ),
                            examples = @ExampleObject(
                                    value = "{\"error\":\"El período debe tener formato yyyy-MM.\"}"
                            )
                    )
            )
    })
    public ResponseEntity<List<LiquidacionApiResponseDTO>> listar(

            @Parameter(
                    description = "ID del empleado"
            )
            @RequestParam(required = false)
            Integer empleadoId,

            @Parameter(
                    description = "ID del festival"
            )
            @RequestParam(required = false)
            Integer festivalId,

            @Parameter(
                    description = "Período (yyyy-MM)"
            )
            @RequestParam(required = false)
            String periodo,

            @Parameter(
                    description = "Estado de envío: true = enviada, false = pendiente",
                    example = "true"
            )

            Principal principal) {

        return ResponseEntity.ok(
                liquidacionService.listarParaApi(
                        principal.getName(),
                        empleadoId,
                        festivalId,
                        periodo
                )
        );
    }

    // POST: generar y registrar una liquidación.
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Generar una liquidación",
            description = "Calcula y registra la liquidación para un empleado, "
                    + "festival y período. El empleado debe pertenecer a la unidad "
                    + "del responsable y la unidad debe participar del festival. "
                    + "La liquidación queda marcada como enviada y disponible "
                    + "para el empleado; este endpoint no envía correo electrónico."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Liquidación creada",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation =
                                            LiquidacionApiResponseDTO.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o liquidación duplicada",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ErrorResponseDTO.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "El usuario no tiene rol RESPONSABLE"
            )
    })
    public ResponseEntity<LiquidacionApiResponseDTO> crear(
            @Valid @RequestBody LiquidacionApiRequestDTO request,
            Principal principal) {

        LiquidacionApiResponseDTO creada =
                liquidacionService.registrarDesdeApi(
                        principal.getName(),
                        request.empleadoId(),
                        request.festivalId(),
                        request.periodo()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creada);
    }
}
