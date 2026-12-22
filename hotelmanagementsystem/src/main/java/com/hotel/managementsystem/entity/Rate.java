package com.hotel.managementsystem.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "Rate")
@Getter
@Setter

public class Rate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    private long rateId;
    @Enumerated(EnumType.STRING)
    private rateType rateType;

    private RoomType roomTypeId;

    private Date validFrom;

    private Date validTo;

    @Enumerated(EnumType.STRING)
    private isActive isActive;
}

