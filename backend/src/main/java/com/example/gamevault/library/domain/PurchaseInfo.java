package com.example.gamevault.library.domain;

import java.time.LocalDate;

public record PurchaseInfo(LocalDate purchasedOn, String purchasedFrom, BigDecimal purchasePrice){
     public PurchaseInfo {
        if (purchasePrice != null &&
            purchasePrice.signum() < 0) {
            throw new IllegalArgumentException(
                "Purchase price cannot be negative."
            );
        }
    }
}