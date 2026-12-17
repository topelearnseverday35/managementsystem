package com.hotel.managementsystem.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "Room_Type")
@Getter
@Setter
public class RoomType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
        private UUID id;
        @Column(name = "company_id")
        private Company companyId;

        private String description;
        private String name;
        private String maxguests;


}
