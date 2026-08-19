package com.example.proyectoAso.loan.business.exception;

/**
 * El recurso solicitado no existe en el almacenamiento (el HashMap devolvio null).
 * Se traduce a HTTP 404.
 */
public class ResourceNotFoundException extends AsoBusinessException {

    public ResourceNotFoundException(String code, String message) {
        super(code, message);
    }
}
