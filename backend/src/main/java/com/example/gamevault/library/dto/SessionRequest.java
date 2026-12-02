package com.example.gamevault.library.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record SessionRequest(
    @NotNull @PastOrPresent LocalDate playedOn,
    @NotNull @Min(1) @Max(1440) Integer minutes
) {}
