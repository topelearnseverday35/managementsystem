package com.hotel.managementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** openingCash is the float in the drawer, in kobo. */
public record OpenShiftRequest(@NotNull @PositiveOrZero Long openingCash) {
}
