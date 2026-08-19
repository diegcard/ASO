package com.example.proyectoAso.loan.business.dto;

import java.math.BigDecimal;

/**
 * Datos de salida del catalogo de productos. Es lo que ve el consumidor del servicio.
 * El DTO nunca expone campos internos del backend, solo lo que el contrato del DFT definio.
 */
public class LoanProductDTO {

    private String productId;
    private String name;
    private String type;
    private String currency;
    private BigDecimal annualNominalRate;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private int minTermMonths;
    private int maxTermMonths;
    private String status;

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getAnnualNominalRate() { return annualNominalRate; }
    public void setAnnualNominalRate(BigDecimal annualNominalRate) { this.annualNominalRate = annualNominalRate; }

    public BigDecimal getMinAmount() { return minAmount; }
    public void setMinAmount(BigDecimal minAmount) { this.minAmount = minAmount; }

    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal maxAmount) { this.maxAmount = maxAmount; }

    public int getMinTermMonths() { return minTermMonths; }
    public void setMinTermMonths(int minTermMonths) { this.minTermMonths = minTermMonths; }

    public int getMaxTermMonths() { return maxTermMonths; }
    public void setMaxTermMonths(int maxTermMonths) { this.maxTermMonths = maxTermMonths; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
