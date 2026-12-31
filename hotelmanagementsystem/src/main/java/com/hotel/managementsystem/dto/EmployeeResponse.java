package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.Employee;
import com.hotel.managementsystem.entity.role;

import java.util.UUID;

public record EmployeeResponse(UUID id, String username, String staffNo, role role) {

    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getId(), e.getUsername(), e.getStaffNo(), e.getRoles());
    }
}
