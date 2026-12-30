package com.hotel.managementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "employee")
@Getter
@Setter
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Generated
    @Column(name = "employee_id", unique = true, nullable = false, insertable = false, updatable = false)
    private long employeeId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

   @Column( nullable = false,name = "staff_number")
   private String staffNo;
    public Employee() {
        // for JPA
    }
}
