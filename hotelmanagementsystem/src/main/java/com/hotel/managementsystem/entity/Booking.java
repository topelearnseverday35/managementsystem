package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table (name = "booking")
@Getter
@Setter
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    private Company hotelId;

    private Customer customerId;

    private RoomType roomTypeId;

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

   private int unitPrice;

   private int unitTotal;
}
