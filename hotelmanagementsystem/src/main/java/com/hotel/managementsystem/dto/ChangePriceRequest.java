package com.hotel.managementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public record ChangePriceRequest(@NotNull @Positive Long price) {
}
