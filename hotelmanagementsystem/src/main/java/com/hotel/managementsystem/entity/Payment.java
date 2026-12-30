package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;
@Entity
@Table(name = "Payment")
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking bookingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id")
    private Shift shift;

    @Enumerated(EnumType.STRING)
    private paymentKind paymentKind;

    @Enumerated(EnumType.STRING)
    private paymentMethod paymentMethod;

    private long Amount;

    @Enumerated(EnumType.STRING)
    private paymentStatus paymentStatus;

    private String reference;


}
