package com.unla.epicentrogourmet.controllers.api;

import com.unla.epicentrogourmet.dto.ErrorResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(1)
@RestControllerAdvice(assignableTypes = PersonalRestController.class)
public class PersonalApiExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(PersonalApiExceptionHandler.class);

    @ExceptionHandler(com.unla.epicentrogourmet.exceptions.UnidadPersonalNoEncontradaException.class)
    public ResponseEntity<ErrorResponseDTO> unidadNoEncontrada(
            com.unla.epicentrogourmet.exceptions.UnidadPersonalNoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> accesoDenegado(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponseDTO> falloInesperado(RuntimeException ex) {
        LOG.error("Falló una operación de Personal: {}", ex.getClass().getSimpleName());
        return ResponseEntity.internalServerError().body(new ErrorResponseDTO("No se pudo completar la operación."));
    }
}
