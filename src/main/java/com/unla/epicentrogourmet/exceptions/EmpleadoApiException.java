package com.unla.epicentrogourmet.exceptions;

import org.springframework.http.HttpStatus;

/** Error de negocio de la API de empleados, con el código HTTP que corresponde (404, 409, 400). */
public class EmpleadoApiException extends RuntimeException {

    private final HttpStatus status;

    public EmpleadoApiException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
