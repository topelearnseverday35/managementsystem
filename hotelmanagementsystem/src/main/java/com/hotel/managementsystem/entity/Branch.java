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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    private String branchName;

    @Column(name = "branch_id")
    private String branchId;
    @Column(name = "company_id")
    private Company company;
    @Column(name = "branch_address")
    private String address;
    private String phone;
    private String email;

}
