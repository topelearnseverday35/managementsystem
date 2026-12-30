package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.rateType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.UUID;

/** price is in kobo. blockHours is for hourly rates only. The dates are inclusive; leave them out for no limit. */
public record CreateRateRequest(
        @NotNull UUID roomTypeId,
        @NotNull rateType type,
        @NotNull @Positive Long price,
        @Positive Integer blockHours,
        LocalDate validFrom,
        LocalDate validTo) {
}
