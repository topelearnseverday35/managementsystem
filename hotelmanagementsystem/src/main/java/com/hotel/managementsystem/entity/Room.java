package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "Room")
@Getter
@Setter
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;


    private RoomType roomTypeId;

    private Company hotelCompanyId;

    private String roomNo;

    private String floorNo;

    private String notes;

    @Enumerated(EnumType.STRING)
    private roomStatus roomStatus;
}
