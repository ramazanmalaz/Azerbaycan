package com.sites.step_def.PttAvm;

import java.math.BigDecimal;

public class PttProduct {
    public String productName;
    public String barcode;
    public BigDecimal priceWithVat; // null = not provided
    public boolean priceWithVatExplicitNull = false;
    public Integer vatRate; // null = not provided
    public boolean vatRateExplicitNull = false;
    public Integer stockQuantity;
    public boolean stockQuantityExplicitNull = false;
    public Boolean active; // null = not provided
    public boolean activeExplicitNull = false;

    @Override
    public String toString() {
        return "PttProduct{" +
                "barcode='" + barcode + '\'' +
                ", priceWithVat=" + priceWithVat +
                ", vatRate=" + vatRate +
                ", stockQuantity=" + stockQuantity +
                ", active=" + active +
                '}';
    }
}
