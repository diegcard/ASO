package com.example.proyectoAso.loan.business.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import com.example.proyectoAso.loan.business.dao.AmortizationRowDAO;

/**
 * Calculo del credito por el sistema de amortizacion frances (cuota fija).
 *
 *   cuota = P * i * (1+i)^n / ((1+i)^n - 1)
 *
 * donde P es el monto, i la tasa efectiva mensual y n el plazo en meses.
 *
 * Se usa BigDecimal y no double porque en calculos de dinero el error de coma flotante
 * se acumula cuota a cuota y el saldo final no cierra en cero.
 */
public final class AmortizationCalculator {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);

    private static final int ESCALA_DINERO = 2;
    private static final int ESCALA_TASA = 8;
    private static final int MESES_ANIO = 12;

    private AmortizationCalculator() {
    }

    /**
     * Convierte la tasa nominal anual del producto en la tasa efectiva mensual usada por la formula.
     */
    public static BigDecimal tasaMensual(BigDecimal tasaNominalAnual) {
        return tasaNominalAnual.divide(BigDecimal.valueOf(MESES_ANIO), ESCALA_TASA, RoundingMode.HALF_UP);
    }

    /**
     * Calcula la cuota fija mensual. Si la tasa es cero, el credito se reparte en partes iguales.
     */
    public static BigDecimal cuotaMensual(BigDecimal monto, BigDecimal tasaMensual, int plazoMeses) {
        if (tasaMensual.compareTo(BigDecimal.ZERO) == 0) {
            return monto.divide(BigDecimal.valueOf(plazoMeses), ESCALA_DINERO, RoundingMode.HALF_UP);
        }
        BigDecimal factor = BigDecimal.ONE.add(tasaMensual).pow(plazoMeses, MC);
        return monto.multiply(tasaMensual, MC)
                .multiply(factor, MC)
                .divide(factor.subtract(BigDecimal.ONE), MC)
                .setScale(ESCALA_DINERO, RoundingMode.HALF_UP);
    }

    /**
     * Construye la tabla de amortizacion mes a mes.
     *
     * En la ultima cuota se abona todo el saldo pendiente en lugar de la porcion teorica de capital;
     * asi el saldo final cierra exactamente en cero y no queda un residuo de centavos por el redondeo.
     */
    public static List<AmortizationRowDAO> tablaAmortizacion(BigDecimal monto, BigDecimal tasaMensual,
                                                             int plazoMeses, BigDecimal cuota) {
        List<AmortizationRowDAO> tabla = new ArrayList<>(plazoMeses);
        BigDecimal saldo = monto.setScale(ESCALA_DINERO, RoundingMode.HALF_UP);

        for (int mes = 1; mes <= plazoMeses; mes++) {
            BigDecimal interes = saldo.multiply(tasaMensual, MC).setScale(ESCALA_DINERO, RoundingMode.HALF_UP);
            BigDecimal capital;
            BigDecimal cuotaDelMes;

            if (mes == plazoMeses) {
                capital = saldo;
                cuotaDelMes = capital.add(interes);
            } else {
                capital = cuota.subtract(interes);
                cuotaDelMes = cuota;
            }

            BigDecimal saldoFinal = saldo.subtract(capital).setScale(ESCALA_DINERO, RoundingMode.HALF_UP);

            AmortizationRowDAO fila = new AmortizationRowDAO();
            fila.setMonth(mes);
            fila.setOpeningBalance(saldo);
            fila.setInstallment(cuotaDelMes);
            fila.setInterestPayment(interes);
            fila.setPrincipalPayment(capital);
            fila.setClosingBalance(saldoFinal);
            tabla.add(fila);

            saldo = saldoFinal;
        }
        return tabla;
    }

    /**
     * Suma los intereses de toda la tabla. Es el costo real del credito.
     */
    public static BigDecimal totalIntereses(List<AmortizationRowDAO> tabla) {
        return tabla.stream()
                .map(AmortizationRowDAO::getInterestPayment)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(ESCALA_DINERO, RoundingMode.HALF_UP);
    }

    /**
     * Suma todo lo que el cliente termina pagando: capital mas intereses.
     */
    public static BigDecimal totalPagado(List<AmortizationRowDAO> tabla) {
        return tabla.stream()
                .map(AmortizationRowDAO::getInstallment)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(ESCALA_DINERO, RoundingMode.HALF_UP);
    }
}
