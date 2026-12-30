package com.hotel.managementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** The new price, in kobo. */
public record ChangePriceRequest(@NotNull @Positive Long price) {
}
