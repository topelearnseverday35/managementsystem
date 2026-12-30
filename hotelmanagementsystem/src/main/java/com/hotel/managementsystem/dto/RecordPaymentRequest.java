package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.paymentKind;
import com.hotel.managementsystem.entity.paymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** amount is in kobo and always positive; kind says whether it came in or went out. */
public record RecordPaymentRequest(
        @NotNull UUID bookingId,
        @NotNull UUID shiftId,
        @NotNull paymentKind kind,
        @NotNull paymentMethod method,
        @NotNull @Positive Long amount,
        @Size(max = 255) String reference) {
}
