package com.example.proyectoAso.loan.business.calculator;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.example.proyectoAso.loan.business.dao.AmortizationRowDAO;

/**
 * Pruebas del calculo financiero. Se valida contra una implementacion independiente con double
 * (tolerancia de un peso) en lugar de contra una constante escrita a mano, para que la prueba
 * verifique la formula y no una cifra copiada de la propia implementacion.
 */
class AmortizationCalculatorTest {

    private static final BigDecimal MONTO = new BigDecimal("10000000");
    private static final BigDecimal TASA_ANUAL = new BigDecimal("0.1800");
    private static final int PLAZO = 24;

    @Test
    void tasaMensual_esLaAnualDivididaEnDoce() {
        BigDecimal tasaMensual = AmortizationCalculator.tasaMensual(TASA_ANUAL);
        assertEquals(0, tasaMensual.compareTo(new BigDecimal("0.015")),
                "18% nominal anual equivale a 1.5% mensual");
    }

    @Test
    void cuotaMensual_coincideConLaFormulaFrancesa() {
        BigDecimal tasaMensual = AmortizationCalculator.tasaMensual(TASA_ANUAL);
        BigDecimal cuota = AmortizationCalculator.cuotaMensual(MONTO, tasaMensual, PLAZO);

        double i = 0.015;
        double factor = Math.pow(1 + i, PLAZO);
        double esperado = 10_000_000d * i * factor / (factor - 1);

        assertEquals(esperado, cuota.doubleValue(), 1.0,
                "La cuota debe coincidir con P*i*(1+i)^n/((1+i)^n-1)");
    }

    @Test
    void cuotaMensual_conTasaCero_repartePorPartesIguales() {
        BigDecimal cuota = AmortizationCalculator.cuotaMensual(new BigDecimal("1200000"), BigDecimal.ZERO, 12);
        assertEquals(0, cuota.compareTo(new BigDecimal("100000.00")),
                "Sin intereses la cuota es el monto dividido en el plazo");
    }

    @Test
    void tablaAmortizacion_tieneUnaFilaPorMes() {
        List<AmortizationRowDAO> tabla = construirTabla();
        assertEquals(PLAZO, tabla.size(), "Debe haber una fila por cada mes del plazo");
        assertEquals(1, tabla.get(0).getMonth());
        assertEquals(PLAZO, tabla.get(PLAZO - 1).getMonth());
    }

    @Test
    void tablaAmortizacion_cierraEnSaldoCero() {
        List<AmortizationRowDAO> tabla = construirTabla();
        BigDecimal saldoFinal = tabla.get(tabla.size() - 1).getClosingBalance();

        assertEquals(0, saldoFinal.compareTo(BigDecimal.ZERO),
                "El saldo tras la ultima cuota debe ser exactamente cero, sin residuo de centavos");
    }

    @Test
    void tablaAmortizacion_laSumaDelCapitalEsElMontoPrestado() {
        List<AmortizationRowDAO> tabla = construirTabla();
        BigDecimal capitalTotal = tabla.stream()
                .map(AmortizationRowDAO::getPrincipalPayment)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(0, capitalTotal.compareTo(MONTO.setScale(2)),
                "Todo el capital prestado debe quedar amortizado");
    }

    @Test
    void totales_elPagoTotalEsCapitalMasIntereses() {
        List<AmortizationRowDAO> tabla = construirTabla();
        BigDecimal intereses = AmortizationCalculator.totalIntereses(tabla);
        BigDecimal pagado = AmortizationCalculator.totalPagado(tabla);

        assertEquals(0, pagado.compareTo(MONTO.add(intereses).setScale(2)),
                "totalPayment debe ser el monto mas los intereses");
        assertTrue(intereses.compareTo(BigDecimal.ZERO) > 0, "Un credito con tasa positiva genera intereses");
    }

    private List<AmortizationRowDAO> construirTabla() {
        BigDecimal tasaMensual = AmortizationCalculator.tasaMensual(TASA_ANUAL);
        BigDecimal cuota = AmortizationCalculator.cuotaMensual(MONTO, tasaMensual, PLAZO);
        return AmortizationCalculator.tablaAmortizacion(MONTO, tasaMensual, PLAZO, cuota);
    }
}
