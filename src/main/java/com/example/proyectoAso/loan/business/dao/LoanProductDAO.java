package com.example.proyectoAso.loan.business.dao;

import java.math.BigDecimal;

/**
 * Representa un producto de credito tal y como lo entregaria el backend (APX).
 * En un servicio ASO real esta clase la genera KERMIT a partir del XML de entrada/salida de la transaccion.
 * Aqui se construye a mano porque el "backend" es un HashMap en memoria.
 */
public class LoanProductDAO {

    private String productId;
    private String name;
    private String type;
    private String currency;
    private BigDecimal annualNominalRate;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private int minTermMonths;
    private int maxTermMonths;
    private boolean active;

    public LoanProductDAO() {
    }

    public LoanProductDAO(String productId, String name, String type, String currency,
                          BigDecimal annualNominalRate, BigDecimal minAmount, BigDecimal maxAmount,
                          int minTermMonths, int maxTermMonths, boolean active) {
        this.productId = productId;
        this.name = name;
        this.type = type;
        this.currency = currency;
        this.annualNominalRate = annualNominalRate;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.minTermMonths = minTermMonths;
        this.maxTermMonths = maxTermMonths;
        this.active = active;
    }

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

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
