package com.hotel.managementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** closingCash is the cash counted in the drawer, in kobo. */
public record CloseShiftRequest(@NotNull @PositiveOrZero Long closingCash, @Size(max = 255) String handoverNote) {
}
