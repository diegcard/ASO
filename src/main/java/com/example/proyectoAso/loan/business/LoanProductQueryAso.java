package com.example.proyectoAso.loan.business;

import com.example.proyectoAso.loan.business.dto.LoanProductDTO;

import java.util.List;

/**
 * Interfaz de la capa Business para la consulta del catalogo de productos de credito.
 * La Facade depende de esta interfaz, nunca de la implementacion.
 */
public interface LoanProductQueryAso {

    /**
     * Lista el catalogo. Los filtros son opcionales: null o vacio significa "sin filtro".
     */
    List<LoanProductDTO> consultarCatalogo(String type, String currency);

    /**
     * Consulta el detalle de un producto. Lanza ResourceNotFoundException si no existe.
     */
    LoanProductDTO consultarProducto(String productId);
}
