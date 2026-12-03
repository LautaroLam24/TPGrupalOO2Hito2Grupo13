package com.unla.epicentrogourmet.exceptions;

public class UnidadPersonalNoEncontradaException extends RuntimeException {

    public UnidadPersonalNoEncontradaException() {
        super("La unidad de venta no existe.");
    }
}
