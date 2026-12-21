package com.example.gamevault.library.dto;

import com.example.gamevault.library.domain.GameStatus;
import com.example.gamevault.library.domain.PurchaseInfo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record GameRequest(
    @NotBlank @Size(max = 120) String title,
    @NotBlank @Size(max = 60) String platform,
    @NotBlank @Size(max = 60) String genre,
    @Size(max = 1500) String description,
    @NotNull GameStatus status,
    @NotNull Boolean favorite,
    @NotNull @Min(0) @Max(100) Integer progress,
    @Min(1) @Max(5) Integer rating,
    @Size(max = 2000) String review,
    @Valid PurchaseInfo purchaseInfo,
    @NotNull Boolean archived
) {}
