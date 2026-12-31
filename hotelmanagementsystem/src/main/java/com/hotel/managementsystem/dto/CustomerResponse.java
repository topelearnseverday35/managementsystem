package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.Customer;

import java.util.UUID;

public record CustomerResponse(UUID id, long customerId, String firstName, String lastName, String phone) {

    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getCustomerId(), c.getPersonId().getFirstName(),
                c.getPersonId().getLastName(), c.getPhone());
    }
}
