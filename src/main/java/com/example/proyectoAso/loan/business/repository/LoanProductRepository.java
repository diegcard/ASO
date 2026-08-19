package com.example.proyectoAso.loan.business.repository;

import com.example.proyectoAso.loan.business.dao.LoanProductDAO;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Base de datos local del catalogo de productos.
 *
 * En un servicio ASO real esta clase no existiria: el Business llamaria a una transaccion APX
 * y el resultado llegaria como DAO. Aqui el HashMap ocupa exactamente ese lugar, de modo que la
 * capa Business no sabe si los datos vienen de un backend o de memoria.
 *
 * Se usa ConcurrentHashMap porque un servicio REST atiende peticiones en paralelo:
 * varios hilos pueden leer el catalogo al mismo tiempo.
 */
@Repository
public class LoanProductRepository {

    private final Map<String, LoanProductDAO> productCatalog = new ConcurrentHashMap<>();

    /**
     * Carga el catalogo al arrancar la aplicacion. Equivale a los datos maestros que
     * en produccion viviria en el host.
     */
    @PostConstruct
    public void cargarCatalogo() {
        guardar(new LoanProductDAO("LP-FREE-001", "Credito de Libre Inversion", "FREE_INVESTMENT", "COP",
                new BigDecimal("0.1800"), new BigDecimal("1000000"), new BigDecimal("80000000"), 6, 60, true));

        guardar(new LoanProductDAO("LP-VEHI-002", "Credito de Vehiculo", "VEHICLE", "COP",
                new BigDecimal("0.1320"), new BigDecimal("15000000"), new BigDecimal("250000000"), 12, 84, true));

        guardar(new LoanProductDAO("LP-MORT-003", "Credito Hipotecario", "MORTGAGE", "COP",
                new BigDecimal("0.1080"), new BigDecimal("50000000"), new BigDecimal("900000000"), 60, 240, true));

        guardar(new LoanProductDAO("LP-PAYR-004", "Credito por Libranza", "PAYROLL", "COP",
                new BigDecimal("0.1560"), new BigDecimal("2000000"), new BigDecimal("120000000"), 12, 96, true));

        // Producto descontinuado: existe en el catalogo pero ya no admite simulaciones.
        // Sirve para probar el caso de error 422 PRODUCT_NOT_AVAILABLE.
        guardar(new LoanProductDAO("LP-EDUC-005", "Credito Educativo", "EDUCATION", "COP",
                new BigDecimal("0.1200"), new BigDecimal("1000000"), new BigDecimal("40000000"), 6, 48, false));
    }

    public void guardar(LoanProductDAO producto) {
        productCatalog.put(producto.getProductId(), producto);
    }

    /**
     * Busca un producto por su identificador. Devuelve Optional vacio cuando la clave no existe
     * en el Map, que es lo que termina siendo un HTTP 404.
     */
    public Optional<LoanProductDAO> buscarPorId(String productId) {
        return Optional.ofNullable(productCatalog.get(productId));
    }

    /**
     * Lista el catalogo aplicando los filtros opcionales que llegan como query params.
     * Un filtro nulo o vacio significa "no filtrar por ese criterio".
     */
    public List<LoanProductDAO> listar(String type, String currency) {
        List<LoanProductDAO> resultado = new ArrayList<>();
        for (LoanProductDAO producto : productCatalog.values()) {
            if (coincide(producto.getType(), type) && coincide(producto.getCurrency(), currency)) {
                resultado.add(producto);
            }
        }
        resultado.sort((a, b) -> a.getProductId().compareTo(b.getProductId()));
        return resultado;
    }

    private boolean coincide(String valorProducto, String filtro) {
        return filtro == null || filtro.isBlank() || filtro.equalsIgnoreCase(valorProducto);
    }
}
