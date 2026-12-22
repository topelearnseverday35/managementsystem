package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "Shift")
@Getter
@Setter
public class Shift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    private Company companyId;

    private Employee employeeId;

    private long openingCash;

    private long closingCash;

    private long expectedCash;

    private String handoverNote;

    @Enumerated(EnumType.STRING)
    private shiftStatus shiftStatus;


}
