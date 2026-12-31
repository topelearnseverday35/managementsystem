package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table (name = "company")
@Getter
@Setter
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Generated
    @Column(name = "company_id", unique = true, nullable = false, insertable = false, updatable = false)
    private long companyId;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "company_phoneNumber")
    private String companyPhone;
    @Column(name = "company_email")

    private String companyEmail;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;


}
