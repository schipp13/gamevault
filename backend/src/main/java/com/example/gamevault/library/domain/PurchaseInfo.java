package com.example.gamevault.library.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.gamevault.library.exception.LibraryRuleViolation;

public record PurchaseInfo(LocalDate purchasedOn, String purchasedFrom, BigDecimal purchasePrice){
     public PurchaseInfo {
        if (purchasePrice != null &&
            purchasePrice.signum() < 0) {
            throw new IllegalArgumentException(
                "Purchase price cannot be negative."
            );
        }

        if (purchasedOn != null &&
            purchasedOn.isAfter(LocalDate.now())) {
            throw new LibraryRuleViolation(
                "Purchase date cannot be in the future."
            );
        }
    }
}