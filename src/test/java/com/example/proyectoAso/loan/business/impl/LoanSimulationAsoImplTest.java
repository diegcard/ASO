package com.example.proyectoAso.loan.business.impl;

import com.example.proyectoAso.loan.business.dto.SimulationRequestDTO;
import com.example.proyectoAso.loan.business.dto.SimulationResponseDTO;
import com.example.proyectoAso.loan.business.exception.BusinessRuleException;
import com.example.proyectoAso.loan.business.exception.InvalidRequestException;
import com.example.proyectoAso.loan.business.exception.ResourceNotFoundException;
import com.example.proyectoAso.loan.business.mapper.SimulationMapper;
import com.example.proyectoAso.loan.business.repository.LoanProductRepository;
import com.example.proyectoAso.loan.business.repository.SimulationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la simulacion: un caso de exito y un caso por cada error previsto en el contrato.
 * Un test por comportamiento, no por metodo.
 */
class LoanSimulationAsoImplTest {

    private static final String PRODUCTO_LIBRE_INVERSION = "LP-FREE-001";
    private static final String PRODUCTO_DESCONTINUADO = "LP-EDUC-005";

    private LoanSimulationAsoImpl loanSimulationAso;
    private SimulationRepository simulationRepository;

    @BeforeEach
    void setUp() {
        LoanProductRepository productRepository = new LoanProductRepository();
        productRepository.cargarCatalogo();
        simulationRepository = new SimulationRepository();
        SimulationMapper mapper = Mappers.getMapper(SimulationMapper.class);
        loanSimulationAso = new LoanSimulationAsoImpl(productRepository, simulationRepository, mapper);
    }

    // ---------- Caso de exito ----------

    @Test
    void simular_conDatosValidos_devuelveLaCuotaYLosTotales() {
        SimulationRequestDTO request = pedir("10000000", 24);

        SimulationResponseDTO respuesta = loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, request, false);

        assertNotNull(respuesta.getSimulationId(), "Toda simulacion recibe un identificador");
        assertTrue(respuesta.getSimulationId().startsWith("SIM-"));
        assertEquals(PRODUCTO_LIBRE_INVERSION, respuesta.getProductId());
        assertEquals("Credito de Libre Inversion", respuesta.getProductName());
        assertEquals(24, respuesta.getTermMonths());
        assertEquals("COP", respuesta.getCurrency());
        assertTrue(respuesta.getMonthlyInstallment().compareTo(BigDecimal.ZERO) > 0);
        assertEquals(0, respuesta.getTotalPayment().compareTo(
                        respuesta.getRequestedAmount().add(respuesta.getTotalInterest()).setScale(2)),
                "totalPayment debe cuadrar con monto + intereses");
    }

    @Test
    void simular_guardaElResultadoEnMemoria() {
        loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("10000000", 24), false);

        assertEquals(1, simulationRepository.cantidad(), "El POST debe dejar la simulacion en el HashMap");
    }

    @Test
    void simular_sinPedirTabla_noDevuelveLaAmortizacion() {
        SimulationResponseDTO respuesta = loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("10000000", 24), false);

        assertNull(respuesta.getAmortizationSchedule(),
                "Con includeSchedule=false la tabla no viaja en la respuesta");
    }

    @Test
    void simular_pidiendoTabla_devuelveUnaFilaPorMes() {
        SimulationResponseDTO respuesta = loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("10000000", 24), true);

        assertNotNull(respuesta.getAmortizationSchedule());
        assertEquals(24, respuesta.getAmortizationSchedule().size());
    }

    @Test
    void simular_sinMoneda_asumeCop() {
        SimulationRequestDTO request = new SimulationRequestDTO(new BigDecimal("10000000"), 24, null, null);

        SimulationResponseDTO respuesta = loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, request, false);

        assertEquals("COP", respuesta.getCurrency(), "currency es opcional y su valor por defecto es COP");
    }

    // ---------- 400 INVALID_REQUEST ----------

    @Test
    void simular_sinMonto_lanzaRequestInvalido() {
        SimulationRequestDTO request = new SimulationRequestDTO(null, 24, "COP", null);

        InvalidRequestException ex = assertThrows(InvalidRequestException.class,
                () -> loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, request, false));

        assertEquals("INVALID_REQUEST", ex.getCode());
    }

    @Test
    void simular_conMontoNegativo_lanzaRequestInvalido() {
        assertThrows(InvalidRequestException.class,
                () -> loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("-500000", 24), false));
    }

    @Test
    void simular_sinPlazo_lanzaRequestInvalido() {
        SimulationRequestDTO request = new SimulationRequestDTO(new BigDecimal("10000000"), null, "COP", null);

        assertThrows(InvalidRequestException.class,
                () -> loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, request, false));
    }

    @Test
    void simular_conCuerpoNulo_lanzaRequestInvalido() {
        assertThrows(InvalidRequestException.class,
                () -> loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, null, false));
    }

    // ---------- 404 PRODUCT_NOT_FOUND ----------

    @Test
    void simular_sobreProductoInexistente_lanzaNotFound() {
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> loanSimulationAso.simular("LP-NO-EXISTE", pedir("10000000", 24), false));

        assertEquals("PRODUCT_NOT_FOUND", ex.getCode());
    }

    @Test
    void simular_validaElFormatoAntesDeBuscarElProducto() {
        SimulationRequestDTO request = new SimulationRequestDTO(null, 24, "COP", null);

        assertThrows(InvalidRequestException.class,
                () -> loanSimulationAso.simular("LP-NO-EXISTE", request, false),
                "Con producto inexistente y request roto manda el 400, porque se valida primero el formato");
    }

    // ---------- 422 reglas de negocio ----------

    @Test
    void simular_conMontoPorDebajoDelMinimo_lanzaMontoFueraDeRango() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("500000", 24), false));

        assertEquals("AMOUNT_OUT_OF_RANGE", ex.getCode());
    }

    @Test
    void simular_conMontoPorEncimaDelMaximo_lanzaMontoFueraDeRango() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("90000000", 24), false));

        assertEquals("AMOUNT_OUT_OF_RANGE", ex.getCode());
    }

    @Test
    void simular_conPlazoFueraDeRango_lanzaPlazoFueraDeRango() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("10000000", 120), false));

        assertEquals("TERM_OUT_OF_RANGE", ex.getCode());
    }

    @Test
    void simular_sobreProductoDescontinuado_lanzaProductoNoDisponible() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> loanSimulationAso.simular(PRODUCTO_DESCONTINUADO, pedir("10000000", 24), false));

        assertEquals("PRODUCT_NOT_AVAILABLE", ex.getCode());
    }

    @Test
    void simular_conMonedaNoSoportada_lanzaMonedaInvalida() {
        SimulationRequestDTO request = new SimulationRequestDTO(new BigDecimal("10000000"), 24, "USD", null);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, request, false));

        assertEquals("CURRENCY_NOT_SUPPORTED", ex.getCode());
    }

    // ---------- Consulta de una simulacion guardada ----------

    @Test
    void consultarSimulacion_recuperaLaQueSeGuardo() {
        SimulationResponseDTO creada = loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("10000000", 24), false);

        SimulationResponseDTO recuperada = loanSimulationAso.consultarSimulacion(creada.getSimulationId(), false);

        assertEquals(creada.getSimulationId(), recuperada.getSimulationId());
        assertEquals(0, creada.getMonthlyInstallment().compareTo(recuperada.getMonthlyInstallment()));
    }

    @Test
    void consultarSimulacion_pidiendoTabla_laDevuelveAunqueElPostNoLaHubieraPedido() {
        SimulationResponseDTO creada = loanSimulationAso.simular(PRODUCTO_LIBRE_INVERSION, pedir("10000000", 24), false);

        SimulationResponseDTO recuperada = loanSimulationAso.consultarSimulacion(creada.getSimulationId(), true);

        assertNotNull(recuperada.getAmortizationSchedule(),
                "La tabla siempre se guarda; includeSchedule solo decide si se muestra");
        assertEquals(24, recuperada.getAmortizationSchedule().size());
    }

    @Test
    void consultarSimulacion_inexistente_lanzaNotFound() {
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> loanSimulationAso.consultarSimulacion("SIM-NOEXISTE", false));

        assertEquals("SIMULATION_NOT_FOUND", ex.getCode());
    }

    private SimulationRequestDTO pedir(String monto, int plazoMeses) {
        return new SimulationRequestDTO(new BigDecimal(monto), plazoMeses, "COP", "1023456789");
    }
}
