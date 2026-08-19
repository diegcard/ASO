package com.example.proyectoAso.loan.facade;

import com.example.proyectoAso.loan.business.dto.ErrorMessageDTO;
import com.example.proyectoAso.loan.business.dto.ErrorResponseDTO;
import com.example.proyectoAso.loan.business.exception.AsoBusinessException;
import com.example.proyectoAso.loan.business.exception.BusinessRuleException;
import com.example.proyectoAso.loan.business.exception.InvalidRequestException;
import com.example.proyectoAso.loan.business.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Traduce las excepciones de la capa Business a codigos HTTP y al JSON de error del contrato.
 *
 * Centralizar esto aqui es lo que permite que el Business lance excepciones de negocio
 * sin saber nada de HTTP, y que todos los errores del servicio salgan con la misma estructura.
 */
@RestControllerAdvice(assignableTypes = LoanSimulatorAso.class)
public class ApiExceptionHandler {

    /** 400 - el request no cumple el formato esperado. */
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponseDTO> manejarRequestInvalido(InvalidRequestException ex) {
        return construir(HttpStatus.BAD_REQUEST, ex, "VALIDATION");
    }

    /** 400 - el JSON venia mal formado y Jackson no pudo deserializarlo. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> manejarJsonIlegible(HttpMessageNotReadableException ex) {
        ErrorMessageDTO mensaje = new ErrorMessageDTO(
                "INVALID_REQUEST",
                "El cuerpo de la peticion no es un JSON valido o los tipos de dato no corresponden.",
                "ERROR",
                "VALIDATION");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponseDTO(List.of(mensaje)));
    }

    /** 404 - la clave no existe en el almacenamiento. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> manejarNoEncontrado(ResourceNotFoundException ex) {
        return construir(HttpStatus.NOT_FOUND, ex, "BUSINESS");
    }

    /** 422 - el request es valido pero rompe una regla del producto. */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponseDTO> manejarReglaDeNegocio(BusinessRuleException ex) {
        return construir(HttpStatus.UNPROCESSABLE_ENTITY, ex, "BUSINESS");
    }

    /** 500 - cualquier cosa no prevista. El detalle interno no se expone al consumidor. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> manejarErrorNoControlado(Exception ex) {
        ErrorMessageDTO mensaje = new ErrorMessageDTO(
                "UNEXPECTED_ERROR",
                "Ocurrio un error inesperado procesando la peticion.",
                "FATAL",
                "TECHNICAL");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponseDTO(List.of(mensaje)));
    }

    private ResponseEntity<ErrorResponseDTO> construir(HttpStatus estado, AsoBusinessException ex, String tipo) {
        ErrorMessageDTO mensaje = new ErrorMessageDTO(ex.getCode(), ex.getMessage(), "ERROR", tipo);
        return ResponseEntity.status(estado).body(new ErrorResponseDTO(List.of(mensaje)));
    }
}
