package com.example.proyectoAso.loan.business.impl;

import com.example.proyectoAso.loan.business.LoanSimulationAso;
import com.example.proyectoAso.loan.business.calculator.AmortizationCalculator;
import com.example.proyectoAso.loan.business.dao.AmortizationRowDAO;
import com.example.proyectoAso.loan.business.dao.LoanProductDAO;
import com.example.proyectoAso.loan.business.dao.SimulationDAO;
import com.example.proyectoAso.loan.business.dto.SimulationRequestDTO;
import com.example.proyectoAso.loan.business.dto.SimulationResponseDTO;
import com.example.proyectoAso.loan.business.exception.BusinessRuleException;
import com.example.proyectoAso.loan.business.exception.InvalidRequestException;
import com.example.proyectoAso.loan.business.exception.ResourceNotFoundException;
import com.example.proyectoAso.loan.business.mapper.SimulationMapper;
import com.example.proyectoAso.loan.business.repository.LoanProductRepository;
import com.example.proyectoAso.loan.business.repository.SimulationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implementacion de la simulacion de creditos.
 *
 * El orden de las validaciones importa y es el mismo que pide el contrato:
 *   1. formato del request      -> 400
 *   2. existencia del producto  -> 404
 *   3. reglas de negocio        -> 422
 * Validar el formato antes de ir al almacenamiento evita consultar por un request que ya venia roto.
 */
@Service
public class LoanSimulationAsoImpl implements LoanSimulationAso {

    private static final String MONEDA_POR_DEFECTO = "COP";

    private final LoanProductRepository productRepository;
    private final SimulationRepository simulationRepository;
    private final SimulationMapper simulationMapper;

    public LoanSimulationAsoImpl(LoanProductRepository productRepository,
                                 SimulationRepository simulationRepository,
                                 SimulationMapper simulationMapper) {
        this.productRepository = productRepository;
        this.simulationRepository = simulationRepository;
        this.simulationMapper = simulationMapper;
    }

    @Override
    public SimulationResponseDTO simular(String productId, SimulationRequestDTO request, boolean includeSchedule) {
        validarRequest(request);

        LoanProductDAO producto = productRepository.buscarPorId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "PRODUCT_NOT_FOUND",
                        "El producto de credito " + productId + " no existe en el catalogo."));

        validarReglasDeNegocio(producto, request);

        SimulationDAO simulacion = calcular(producto, request);
        simulationRepository.guardar(simulacion);

        return construirRespuesta(simulacion, includeSchedule);
    }

    @Override
    public SimulationResponseDTO consultarSimulacion(String simulationId, boolean includeSchedule) {
        SimulationDAO simulacion = simulationRepository.buscarPorId(simulationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "SIMULATION_NOT_FOUND",
                        "La simulacion " + simulationId + " no existe o ya no esta disponible."));
        return construirRespuesta(simulacion, includeSchedule);
    }

    /**
     * Valida que el request este bien formado. Todo lo que falle aqui es un 400.
     */
    private void validarRequest(SimulationRequestDTO request) {
        if (request == null) {
            throw new InvalidRequestException("El cuerpo de la peticion es obligatorio.");
        }
        if (request.getAmount() == null) {
            throw new InvalidRequestException("El campo amount es obligatorio.");
        }
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("El campo amount debe ser mayor que cero.");
        }
        if (request.getTermMonths() == null) {
            throw new InvalidRequestException("El campo termMonths es obligatorio.");
        }
        if (request.getTermMonths() <= 0) {
            throw new InvalidRequestException("El campo termMonths debe ser mayor que cero.");
        }
    }

    /**
     * Valida el request contra las condiciones del producto. Todo lo que falle aqui es un 422:
     * la peticion esta bien construida, pero el negocio no la permite.
     */
    private void validarReglasDeNegocio(LoanProductDAO producto, SimulationRequestDTO request) {
        if (!producto.isActive()) {
            throw new BusinessRuleException(
                    "PRODUCT_NOT_AVAILABLE",
                    "El producto " + producto.getProductId() + " no esta disponible para simulacion.");
        }

        String moneda = resolverMoneda(request.getCurrency());
        if (!moneda.equalsIgnoreCase(producto.getCurrency())) {
            throw new BusinessRuleException(
                    "CURRENCY_NOT_SUPPORTED",
                    "El producto " + producto.getProductId() + " solo opera en " + producto.getCurrency() + ".");
        }

        BigDecimal monto = request.getAmount();
        if (monto.compareTo(producto.getMinAmount()) < 0 || monto.compareTo(producto.getMaxAmount()) > 0) {
            throw new BusinessRuleException(
                    "AMOUNT_OUT_OF_RANGE",
                    "El monto solicitado debe estar entre " + producto.getMinAmount()
                            + " y " + producto.getMaxAmount() + " " + producto.getCurrency() + ".");
        }

        int plazo = request.getTermMonths();
        if (plazo < producto.getMinTermMonths() || plazo > producto.getMaxTermMonths()) {
            throw new BusinessRuleException(
                    "TERM_OUT_OF_RANGE",
                    "El plazo debe estar entre " + producto.getMinTermMonths()
                            + " y " + producto.getMaxTermMonths() + " meses.");
        }
    }

    /**
     * Ejecuta el calculo financiero y arma el DAO que se guarda en memoria.
     * La tabla siempre se calcula completa; que se devuelva o no es una decision de presentacion.
     */
    private SimulationDAO calcular(LoanProductDAO producto, SimulationRequestDTO request) {
        BigDecimal tasaMensual = AmortizationCalculator.tasaMensual(producto.getAnnualNominalRate());
        BigDecimal cuota = AmortizationCalculator.cuotaMensual(request.getAmount(), tasaMensual, request.getTermMonths());
        List<AmortizationRowDAO> tabla = AmortizationCalculator.tablaAmortizacion(
                request.getAmount(), tasaMensual, request.getTermMonths(), cuota);

        SimulationDAO simulacion = new SimulationDAO();
        simulacion.setSimulationId("SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        simulacion.setProductId(producto.getProductId());
        simulacion.setProductName(producto.getName());
        simulacion.setCustomerDocumentNumber(request.getCustomerDocumentNumber());
        simulacion.setRequestedAmount(request.getAmount());
        simulacion.setTermMonths(request.getTermMonths());
        simulacion.setCurrency(producto.getCurrency());
        simulacion.setAnnualNominalRate(producto.getAnnualNominalRate());
        simulacion.setMonthlyEffectiveRate(tasaMensual);
        simulacion.setMonthlyInstallment(cuota);
        simulacion.setTotalInterest(AmortizationCalculator.totalIntereses(tabla));
        simulacion.setTotalPayment(AmortizationCalculator.totalPagado(tabla));
        simulacion.setSimulationDate(OffsetDateTime.now());
        simulacion.setAmortizationSchedule(tabla);
        return simulacion;
    }

    /**
     * Mapea el DAO a DTO y recorta la tabla de amortizacion cuando no fue solicitada.
     */
    private SimulationResponseDTO construirRespuesta(SimulationDAO simulacion, boolean includeSchedule) {
        SimulationResponseDTO respuesta = simulationMapper.toDTO(simulacion);
        if (!includeSchedule) {
            respuesta.setAmortizationSchedule(null);
        }
        return respuesta;
    }

    private String resolverMoneda(String currency) {
        return (currency == null || currency.isBlank()) ? MONEDA_POR_DEFECTO : currency;
    }
}
