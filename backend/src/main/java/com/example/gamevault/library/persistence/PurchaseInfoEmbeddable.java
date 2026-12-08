package com.example.gamevault.library.persistence;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;
import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable 
public class PurchaseInfoEmbeddable {
    
    @Column (name = "purchased_on")
    private LocalDate purchasedOn;

    @Column (name = "purchased_from", length = 150)
    private String purchasedFrom;

    @Column (name = "purchase_price", precision = 10, scale = 2)
    private BigDecimal purchasePrice;

    protected PurchaseInfoEmbeddable() {}
    
    PurchaseInfoEmbeddable(LocalDate purchasedOn, String purchasedFrom, BigDecimal purchasePrice) {
        this.purchasedOn = purchasedOn;
        this.purchasedFrom = purchasedFrom;
        this.purchasePrice = purchasePrice;
    }

    public LocalDate getPurchasedOn() {
        return purchasedOn;
    }

    public String getPurchasedFrom() {
        return purchasedFrom;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }
}
