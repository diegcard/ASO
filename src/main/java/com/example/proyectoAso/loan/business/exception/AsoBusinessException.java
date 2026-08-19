package com.example.proyectoAso.loan.business.exception;

/**
 * Excepcion base del servicio. Lleva el codigo de negocio que viaja en el JSON de error,
 * de forma que la capa Facade solo tiene que decidir el codigo HTTP y no reconstruir el mensaje.
 */
public abstract class AsoBusinessException extends RuntimeException {

    private final String code;

    protected AsoBusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
