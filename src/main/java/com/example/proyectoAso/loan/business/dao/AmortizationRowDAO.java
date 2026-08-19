package com.example.proyectoAso.loan.business.dao;

import java.math.BigDecimal;

/**
 * Una fila de la tabla de amortizacion: el detalle de lo que pasa en un mes del credito.
 */
public class AmortizationRowDAO {

    private int month;
    private BigDecimal openingBalance;
    private BigDecimal installment;
    private BigDecimal interestPayment;
    private BigDecimal principalPayment;
    private BigDecimal closingBalance;

    public AmortizationRowDAO() {
    }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public BigDecimal getOpeningBalance() { return openingBalance; }
    public void setOpeningBalance(BigDecimal openingBalance) { this.openingBalance = openingBalance; }

    public BigDecimal getInstallment() { return installment; }
    public void setInstallment(BigDecimal installment) { this.installment = installment; }

    public BigDecimal getInterestPayment() { return interestPayment; }
    public void setInterestPayment(BigDecimal interestPayment) { this.interestPayment = interestPayment; }

    public BigDecimal getPrincipalPayment() { return principalPayment; }
    public void setPrincipalPayment(BigDecimal principalPayment) { this.principalPayment = principalPayment; }

    public BigDecimal getClosingBalance() { return closingBalance; }
    public void setClosingBalance(BigDecimal closingBalance) { this.closingBalance = closingBalance; }
}
