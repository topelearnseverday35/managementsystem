package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.rateType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.UUID;

public record CreateRateRequest(
        @NotNull UUID roomTypeId,
        @NotNull rateType type,
        @NotNull @Positive Long price,
        @Positive Integer blockHours,
        LocalDate validFrom,
        LocalDate validTo) {
}
