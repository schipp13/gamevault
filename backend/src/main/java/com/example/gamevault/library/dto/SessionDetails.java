package com.example.gamevault.library.dto;

import java.time.LocalDate;

public record SessionDetails(Long id, LocalDate playedOn, int minutes) {}
