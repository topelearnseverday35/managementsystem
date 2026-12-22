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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    private Booking bookingId;

    @Enumerated(EnumType.STRING)
    private paymentKind paymentKind;

    @Enumerated(EnumType.STRING)
    private paymentMethod paymentMethod;

    private long Amount;

    @Enumerated(EnumType.STRING)
    private paymentStatus paymentStatus;

    private String reference;


}
