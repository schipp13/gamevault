package com.example.gamevault.library.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseInfoDTO(LocalDate purchasedOn, String purchasedFrom, BigDecimal purchasePrice, String purchaseStatus) {}
