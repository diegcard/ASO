package com.example.proyectoAso.loan.business.exception;

/**
 * El request esta bien formado pero viola una regla de negocio del producto
 * (monto fuera de rango, plazo no permitido, moneda distinta, producto inactivo).
 * Se traduce a HTTP 422.
 */
public class BusinessRuleException extends AsoBusinessException {

    public BusinessRuleException(String code, String message) {
        super(code, message);
    }
}
