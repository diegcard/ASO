package com.example.proyectoAso.loan.business.impl;

import com.example.proyectoAso.loan.business.LoanProductQueryAso;
import com.example.proyectoAso.loan.business.dao.LoanProductDAO;
import com.example.proyectoAso.loan.business.dto.LoanProductDTO;
import com.example.proyectoAso.loan.business.exception.ResourceNotFoundException;
import com.example.proyectoAso.loan.business.mapper.LoanProductMapper;
import com.example.proyectoAso.loan.business.repository.LoanProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementacion de la consulta del catalogo.
 * Orquesta el llamado al almacenamiento (que sustituye al APX) y el mapeo DAO -> DTO.
 */
@Service
public class LoanProductQueryAsoImpl implements LoanProductQueryAso {

    private final LoanProductRepository productRepository;
    private final LoanProductMapper productMapper;

    public LoanProductQueryAsoImpl(LoanProductRepository productRepository, LoanProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public List<LoanProductDTO> consultarCatalogo(String type, String currency) {
        List<LoanProductDAO> productos = productRepository.listar(type, currency);
        return productMapper.toDTOList(productos);
    }

    @Override
    public LoanProductDTO consultarProducto(String productId) {
        LoanProductDAO producto = productRepository.buscarPorId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "PRODUCT_NOT_FOUND",
                        "El producto de credito " + productId + " no existe en el catalogo."));
        return productMapper.toDTO(producto);
    }
}
