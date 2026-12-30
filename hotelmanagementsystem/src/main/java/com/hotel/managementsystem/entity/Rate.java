package com.hotel.managementsystem.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;

import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "Rate")
@Getter
@Setter

public class Rate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Generated
    @Column(name = "rate_id", unique = true, nullable = false, insertable = false, updatable = false)
    private long rateId;
    @Enumerated(EnumType.STRING)
    private rateType rateType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomTypeId;

    /** In kobo. */
    private long price;

    /** Length of an hourly block; null for nightly rates. */
    private Integer blockHours;

    private Date validFrom;

    private Date validTo;

    @Enumerated(EnumType.STRING)
    private isActive isActive;
}

