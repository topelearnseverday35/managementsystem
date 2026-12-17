package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "person")
@Getter
@Setter
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(name = "employee_id", unique = true)
    private long employeeId;

    @Column(name = "person_id")
   private Person personid;


    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "username", nullable = false, unique = true)
    private String username;
    @Column(name = "password", nullable = false)
    private String password;
   @Column(name = "hired_at")
   private Date hired_at;

   @Enumerated(EnumType.STRING)
   @Column( nullable = false)
   private role roles;

   @Enumerated(EnumType.STRING)
   @Column( nullable = false)
   private status status;

   @Column( nullable = false,name = "staff_number")
   private String staffNo;
    protected Employee() {
        // for JPA
    }
}
