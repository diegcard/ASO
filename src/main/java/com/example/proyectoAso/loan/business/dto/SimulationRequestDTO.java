package com.example.proyectoAso.loan.business.dto;

import java.math.BigDecimal;

/**
 * Datos de entrada del POST de simulacion (body).
 * El productId no viaja aqui: es un path param, porque identifica el recurso sobre el que se simula.
 */
public class SimulationRequestDTO {

    private BigDecimal amount;
    private Integer termMonths;
    private String currency;
    private String customerDocumentNumber;

    public SimulationRequestDTO() {
    }

    public SimulationRequestDTO(BigDecimal amount, Integer termMonths, String currency, String customerDocumentNumber) {
        this.amount = amount;
        this.termMonths = termMonths;
        this.currency = currency;
        this.customerDocumentNumber = customerDocumentNumber;
    }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getCustomerDocumentNumber() { return customerDocumentNumber; }
    public void setCustomerDocumentNumber(String customerDocumentNumber) { this.customerDocumentNumber = customerDocumentNumber; }
}
