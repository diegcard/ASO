package com.example.proyectoAso.loan.business.impl;

import com.example.proyectoAso.loan.business.dao.LoanProductDAO;
import com.example.proyectoAso.loan.business.dto.LoanProductDTO;
import com.example.proyectoAso.loan.business.exception.ResourceNotFoundException;
import com.example.proyectoAso.loan.business.mapper.LoanProductMapper;
import com.example.proyectoAso.loan.business.repository.LoanProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas de la consulta del catalogo.
 * Se usa el repositorio real porque su almacenamiento es un HashMap en memoria:
 * no hay nada externo que mockear.
 */
class LoanProductQueryAsoImplTest {

    private LoanProductQueryAsoImpl loanProductQueryAso;

    @BeforeEach
    void setUp() {
        LoanProductRepository repository = new LoanProductRepository();
        repository.cargarCatalogo();
        LoanProductMapper mapper = Mappers.getMapper(LoanProductMapper.class);
        loanProductQueryAso = new LoanProductQueryAsoImpl(repository, mapper);
    }

    @Test
    void consultarCatalogo_sinFiltros_devuelveTodosLosProductos() {
        List<LoanProductDTO> catalogo = loanProductQueryAso.consultarCatalogo(null, null);

        assertEquals(5, catalogo.size(), "El catalogo precargado tiene 5 productos");
        assertFalse(catalogo.isEmpty());
    }

    @Test
    void consultarCatalogo_filtrandoPorTipo_devuelveSoloEseTipo() {
        List<LoanProductDTO> catalogo = loanProductQueryAso.consultarCatalogo("VEHICLE", null);

        assertEquals(1, catalogo.size());
        assertEquals("LP-VEHI-002", catalogo.get(0).getProductId());
    }

    @Test
    void consultarCatalogo_conFiltroQueNoCoincide_devuelveListaVacia() {
        List<LoanProductDTO> catalogo = loanProductQueryAso.consultarCatalogo("CRYPTO", null);

        assertEquals(0, catalogo.size(), "Un filtro sin coincidencias devuelve 200 con lista vacia, no un 404");
    }

    @Test
    void consultarProducto_existente_devuelveElDetalle() {
        LoanProductDTO producto = loanProductQueryAso.consultarProducto("LP-FREE-001");

        assertEquals("LP-FREE-001", producto.getProductId());
        assertEquals("Credito de Libre Inversion", producto.getName());
        assertEquals("ACTIVE", producto.getStatus());
        assertEquals(0, producto.getAnnualNominalRate().compareTo(new BigDecimal("0.1800")));
    }

    @Test
    void consultarProducto_descontinuado_seMarcaComoInactivo() {
        LoanProductDTO producto = loanProductQueryAso.consultarProducto("LP-EDUC-005");

        assertEquals("INACTIVE", producto.getStatus(),
                "El booleano interno active se traduce al status del contrato");
    }

    @Test
    void consultarProducto_inexistente_lanzaNotFound() {
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> loanProductQueryAso.consultarProducto("LP-NO-EXISTE"));

        assertEquals("PRODUCT_NOT_FOUND", ex.getCode());
    }
}
