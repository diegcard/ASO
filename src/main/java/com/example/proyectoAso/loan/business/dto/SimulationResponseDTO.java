package com.example.proyectoAso.loan.business.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Datos de salida de una simulacion exitosa.
 * La tabla de amortizacion solo se serializa cuando el consumidor la pidio con includeSchedule=true.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SimulationResponseDTO {

    private String simulationId;
    private String productId;
    private String productName;
    private String customerDocumentNumber;
    private BigDecimal requestedAmount;
    private int termMonths;
    private String currency;
    private BigDecimal annualNominalRate;
    private BigDecimal monthlyEffectiveRate;
    private BigDecimal monthlyInstallment;
    private BigDecimal totalInterest;
    private BigDecimal totalPayment;
    private OffsetDateTime simulationDate;
    private List<AmortizationRowDTO> amortizationSchedule;

    public String getSimulationId() { return simulationId; }
    public void setSimulationId(String simulationId) { this.simulationId = simulationId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCustomerDocumentNumber() { return customerDocumentNumber; }
    public void setCustomerDocumentNumber(String customerDocumentNumber) { this.customerDocumentNumber = customerDocumentNumber; }

    public BigDecimal getRequestedAmount() { return requestedAmount; }
    public void setRequestedAmount(BigDecimal requestedAmount) { this.requestedAmount = requestedAmount; }

    public int getTermMonths() { return termMonths; }
    public void setTermMonths(int termMonths) { this.termMonths = termMonths; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getAnnualNominalRate() { return annualNominalRate; }
    public void setAnnualNominalRate(BigDecimal annualNominalRate) { this.annualNominalRate = annualNominalRate; }

    public BigDecimal getMonthlyEffectiveRate() { return monthlyEffectiveRate; }
    public void setMonthlyEffectiveRate(BigDecimal monthlyEffectiveRate) { this.monthlyEffectiveRate = monthlyEffectiveRate; }

    public BigDecimal getMonthlyInstallment() { return monthlyInstallment; }
    public void setMonthlyInstallment(BigDecimal monthlyInstallment) { this.monthlyInstallment = monthlyInstallment; }

    public BigDecimal getTotalInterest() { return totalInterest; }
    public void setTotalInterest(BigDecimal totalInterest) { this.totalInterest = totalInterest; }

    public BigDecimal getTotalPayment() { return totalPayment; }
    public void setTotalPayment(BigDecimal totalPayment) { this.totalPayment = totalPayment; }

    public OffsetDateTime getSimulationDate() { return simulationDate; }
    public void setSimulationDate(OffsetDateTime simulationDate) { this.simulationDate = simulationDate; }

    public List<AmortizationRowDTO> getAmortizationSchedule() { return amortizationSchedule; }
    public void setAmortizationSchedule(List<AmortizationRowDTO> amortizationSchedule) { this.amortizationSchedule = amortizationSchedule; }
}
