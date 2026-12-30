package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.Booking;
import com.hotel.managementsystem.entity.Room;
import com.hotel.managementsystem.entity.bookingStatus;
import com.hotel.managementsystem.entity.rateType;

import java.time.Instant;
import java.util.UUID;

/** unitPrice is per night or per hourly block; total is for the whole stay. Both are in kobo. */
public record BookingResponse(UUID id, UUID roomId, Instant checkIn, Instant checkOut, bookingStatus status,
                              rateType rateType, long unitPrice, long total, String roomNo, UUID customerId,
                              String cancelReason) {

    public static BookingResponse from(Booking b) {
        Room room = b.getRoom();   // older bookings may have no room or customer
        return new BookingResponse(b.getId(), room == null ? null : room.getId(), b.getCheckIn(), b.getCheckOut(),
                b.getBookingStatus(), b.getRateType(), b.getUnitPrice(), b.getUnitTotal(),
                room == null ? null : room.getRoomNo(),
                b.getCustomerId() == null ? null : b.getCustomerId().getId(), b.getCancel_reason());
    }
}
