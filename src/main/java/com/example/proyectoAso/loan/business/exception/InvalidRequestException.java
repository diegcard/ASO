package com.example.proyectoAso.loan.business.exception;

/**
 * El request esta mal formado: falta un campo obligatorio o el valor no tiene sentido.
 * Se traduce a HTTP 400.
 */
public class InvalidRequestException extends AsoBusinessException {

    public InvalidRequestException(String message) {
        super("INVALID_REQUEST", message);
    }
}
