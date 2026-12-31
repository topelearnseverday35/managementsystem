package com.hotel.managementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record OpenShiftRequest(@NotNull @PositiveOrZero Long openingCash) {
}
