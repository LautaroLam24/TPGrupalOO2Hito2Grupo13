package com.unla.epicentrogourmet.controllers.api;

import com.unla.epicentrogourmet.dto.*;
import com.unla.epicentrogourmet.entities.CategoriaCocina;
import com.unla.epicentrogourmet.entities.Turno;
import com.unla.epicentrogourmet.services.implementation.AltaPersonalRestService;
import com.unla.epicentrogourmet.services.implementation.ConsultaPersonalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(path = "/api/v1/personal", produces = APPLICATION_JSON_VALUE)

@Tag(name = "Personal", description = "Alta y consulta del personal de la unidad del responsable")
@SecurityScheme(name = "sesionPersonal", type = SecuritySchemeType.APIKEY, in = SecuritySchemeIn.COOKIE,
        paramName = "JSESSIONID", description = "Sesión de responsable en /login. PERSONAL_DEMO_ENABLED habilita las unidades de prueba declaradas.")
@SecurityRequirement(name = "sesionPersonal")
@ApiResponse(responseCode = "401", description = "Sesión ausente o vencida",
        content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDTO.class),
                examples = @ExampleObject(value = "{\"error\":\"Se requiere iniciar sesión.\"}")))
@ApiResponse(responseCode = "403", description = "Sin autorización para gestionar personal o token CSRF inválido",
        content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDTO.class),
                examples = @ExampleObject(value = "{\"error\":\"Acceso denegado.\"}")))
@ApiResponse(responseCode = "404", description = "La unidad de venta no existe",
        content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDTO.class),
                examples = @ExampleObject(value = "{\"error\":\"La unidad de venta no existe.\"}")))
@ApiResponse(responseCode = "500", description = "Error inesperado",
        content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDTO.class),
                examples = @ExampleObject(value = "{\"error\":\"No se pudo completar la operación.\"}")))
public class PersonalRestController {

    private static final String EJEMPLO_CAJERO = """
            {"unidadId":1,"tipoEmpleado":"CAJERO","nombre":"Lucía","apellido":"Benítez","dni":39123456,
             "fechaNacimiento":"1995-08-12","fechaIngreso":"2026-03-01",
             "email":"lucia.benitez@example.test","turno":"NOCHE"}
            """;
    private static final String EJEMPLO_COCINA = """
            {"unidadId":2,"tipoEmpleado":"COCINA","nombre":"Tomás","apellido":"Ibarra","dni":40123457,
             "fechaNacimiento":"1997-04-16","fechaIngreso":"2026-04-15",
             "email":"tomas.ibarra@example.test","categoria":"AYUDANTE","especialidad":"Pastas frescas"}
            """;
    private static final String EJEMPLO_PERSONAL = """
            {"id":3,"tipoEmpleado":"CAJERO","nombre":"Lucía","apellido":"Benítez","dni":39123456,
             "fechaIngreso":"2026-03-01","baja":false,"turno":"NOCHE"}
            """;

    private final ConsultaPersonalService consulta;
    private final AltaPersonalRestService alta;

    public PersonalRestController(ConsultaPersonalService consulta, AltaPersonalRestService alta) {
        this.consulta = consulta;
        this.alta = alta;
    }

    @GetMapping
    @Operation(summary = "Consultar personal",
            description = "Combina los filtros informados con AND. Sin filtros incluye activos y bajas del alcance autorizado. "
                    + "Sin coincidencias devuelve []. También prepara la cookie XSRF-TOKEN para el alta.")
    @ApiResponse(responseCode = "200", description = "Personal de la unidad",
            headers = @io.swagger.v3.oas.annotations.headers.Header(name = "X-XSRF-TOKEN",
                    description = "Token disponible para clientes HTTP. Swagger UI envía la cookie CSRF automáticamente", schema = @Schema(type = "string")),
            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = PersonalResponseDTO.class)),
                    examples = {@ExampleObject(name = "Con coincidencias", value = "[" + EJEMPLO_PERSONAL + "]"),
                            @ExampleObject(name = "Sin coincidencias", value = "[]")}))
    @ApiResponse(responseCode = "400", description = "Filtro inválido",
            content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDTO.class),
                    examples = @ExampleObject(value = "{\"error\":\"El DNI debe ser positivo.\"}")))
    public ResponseEntity<List<PersonalResponseDTO>> listar(
            @Parameter(description = "ID de unidad existente. Si se omite consulta el alcance autorizado.")
            @RequestParam(required = false) Integer unidadId,
            @Parameter(description = "Parte del apellido, sin distinguir mayúsculas. Ejemplo: ben")
            @RequestParam(required = false) String apellido,
            @Parameter(description = "DNI positivo y exacto. Ejemplo: 39123456")
            @RequestParam(required = false) Integer dni,
            @Parameter(description = "Subtipo de personal. Ejemplo: CAJERO")
            @RequestParam(required = false) TipoEmpleado tipoEmpleado,
            @Parameter(description = "Fecha de ingreso mínima, inclusiva (yyyy-MM-dd). Ejemplo: 2026-01-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate fechaIngresoDesde,
            @Parameter(description = "Fecha de ingreso máxima, inclusiva (yyyy-MM-dd). Ejemplo: 2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate fechaIngresoHasta,
            @Parameter(description = "Turno de cajeros, incluidos turnos históricos. Ejemplo: NOCHE")
            @RequestParam(required = false) Turno turno,
            @Parameter(description = "Categoría de empleados de cocina. Ejemplo: AYUDANTE")
            @RequestParam(required = false) CategoriaCocina categoria,
            @Parameter(description = "true para bajas, false para activos. Si se omite incluye ambos. Ejemplo: false")
            @RequestParam(required = false) Boolean baja,
            Principal principal, @Parameter(hidden = true) CsrfToken csrfToken) {
        return ResponseEntity.ok().header(csrfToken.getHeaderName(), csrfToken.getToken()).body(consulta.filtrar(principal == null ? null : principal.getName(),
                new FiltroPersonalDTO(unidadId, apellido, dni, tipoEmpleado, fechaIngresoDesde, fechaIngresoHasta,
                        turno, categoria, baja)));
    }

    @PostMapping(consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Registrar personal", description = "Crea un cajero o empleado de cocina y su cuenta. "
            + "unidadId selecciona una unidad existente dentro del alcance autorizado. Las credenciales se envían tras confirmar el alta. "
            + "Si el correo falla, el registro se conserva y el estado del envío es FALLIDO. "
            + "Swagger UI envía CSRF automáticamente. La demo local permite las unidades declaradas en PERSONAL_DEMO_UNIT_IDS.")
    @ApiResponse(responseCode = "201", description = "Personal registrado",
            content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = PersonalAltaResponseDTO.class),
                    examples = {@ExampleObject(name = "Correo enviado", value = "{\"personal\":" + EJEMPLO_PERSONAL
                            + ",\"estadoEnvioCredenciales\":\"ENVIADO\"}"),
                            @ExampleObject(name = "SMTP fallido", value = "{\"personal\":" + EJEMPLO_PERSONAL
                                    + ",\"estadoEnvioCredenciales\":\"FALLIDO\"}")}))
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDTO.class),
                    examples = @ExampleObject(value = "{\"error\":\"El empleado debe tener al menos 18 años.\"}")))
    @ApiResponse(responseCode = "409", description = "DNI o correo duplicado",
            content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponseDTO.class),
                    examples = @ExampleObject(value = "{\"error\":\"Ya existe un empleado con ese DNI.\"}")))
    public ResponseEntity<PersonalAltaResponseDTO> registrar(Principal principal,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PersonalAltaRequestDTO.EsquemaAlta.class),
                            examples = {@ExampleObject(name = "Cajero", value = EJEMPLO_CAJERO),
                                    @ExampleObject(name = "Cocina", value = EJEMPLO_COCINA)}))
            @Valid @RequestBody PersonalAltaRequestDTO solicitud) {
        return ResponseEntity.status(CREATED).body(alta.registrar(principal == null ? null : principal.getName(), solicitud));
    }
}
