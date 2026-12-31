package com.hotel.managementsystem.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

        @Entity
        @Table(name = "Hotel_Branch")
        @Getter
        @Setter
public class Branch {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String branchName;

    @Column(name = "branch_id")
    private String branchId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    @Column(name = "branch_address")
    private String address;
    private String phone;
    private String email;

}
