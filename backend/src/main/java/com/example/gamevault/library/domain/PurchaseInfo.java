package com.example.gamevault.library.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.gamevault.library.exception.LibraryRuleViolation;

public record PurchaseInfo(LocalDate purchasedOn, String purchasedFrom, BigDecimal purchasePrice, String purchaseStatus){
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

        if (purchaseStatus == null || purchaseStatus.isBlank()) {
            purchaseStatus = "UNKNOWN";
        } else {
            purchaseStatus = purchaseStatus.toUpperCase();
        }        
        
        switch (purchaseStatus) {
            case "FREE" -> {
                if (purchasePrice != null && purchasePrice.compareTo(BigDecimal.ZERO) > 0) {
                    throw new LibraryRuleViolation("A free game cannot have a price greater than 0.");
                }
                purchasePrice = BigDecimal.ZERO;
            }
            case "PAID" -> {
                if (purchasePrice == null || purchasePrice.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new LibraryRuleViolation("A paid game must have a price greater than 0.");
                }
            }
            case "UNKNOWN" -> {
            }
            default -> throw new LibraryRuleViolation("Invalid purchase status: " + purchaseStatus);
        }
    }
}