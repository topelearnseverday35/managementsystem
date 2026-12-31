package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table (name = "booking")
@Getter
@Setter
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Company hotelId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomTypeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id")
    private Shift shift;

    private Instant checkIn;

    private Instant checkOut;

    private String phone;

    @Enumerated(EnumType.STRING)
    private flagged flagged;

    private String flagNote;

    @Enumerated(EnumType.STRING)
    private rateType rateType;

    @Enumerated(EnumType.STRING)
    private bookingSource bookingSource;

    @Enumerated(EnumType.STRING)
    private bookingStatus bookingStatus;

   private int guestCount;

   private String cancel_reason;

   private long unitPrice;

   private long unitTotal;
}
