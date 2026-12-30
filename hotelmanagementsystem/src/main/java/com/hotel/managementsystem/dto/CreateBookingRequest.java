package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.bookingSource;
import com.hotel.managementsystem.entity.rateType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/** Has no price, hotel, room type or status: the server works those out itself. */
public record CreateBookingRequest(
        @NotNull UUID roomId,
        UUID customerId,
        UUID shiftId,
        @NotNull Instant checkIn,
        @NotNull Instant checkOut,
        @NotNull rateType rateType,
        @NotNull bookingSource source,
        @NotNull @Positive Integer guestCount,
        @Size(max = 255) String phone) {
}
