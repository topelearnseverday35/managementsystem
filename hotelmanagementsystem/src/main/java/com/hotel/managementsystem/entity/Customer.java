package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table (name = "customer")
@Getter
@Setter

public class Customer {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Generated
    @Column(name = "customer_id", unique = true, nullable = false, insertable = false, updatable = false)
    private long customerId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private Person personId;

    @Column(name = "nationality", length = 100)
    private String nationality;

    @Column(name = "id_number", nullable = false, length = 100)
    private String idNumber;

    @Column(name = "id_type" , nullable = false, length = 100)
    private String idType;


    @Column(name = "address", nullable = false, updatable = false)
    private String  address;

    @Column(name = "phoneNumber", nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    private flagged flagged;

    private String flagNote;

    public Customer() {
    }
}
