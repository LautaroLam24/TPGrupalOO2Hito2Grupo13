package com.unla.epicentrogourmet.controllers.api;

import com.unla.epicentrogourmet.dto.ErrorResponseDTO;
import com.unla.epicentrogourmet.exceptions.EmpleadoApiException;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte los errores de EmpleadoRestController en {"error": "mensaje"} con su código HTTP. */
@Order(1)
@RestControllerAdvice(assignableTypes = EmpleadoRestController.class)
public class EmpleadoApiExceptionHandler {

    @ExceptionHandler(EmpleadoApiException.class)
    public ResponseEntity<ErrorResponseDTO> manejar(EmpleadoApiException ex) {
        return ResponseEntity.status(ex.getStatus()).body(new ErrorResponseDTO(ex.getMessage()));
    }
}
