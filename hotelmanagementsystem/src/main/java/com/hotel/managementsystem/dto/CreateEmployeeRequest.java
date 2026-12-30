package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateEmployeeRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(max = 100) String username,
        // bcrypt only reads the first 72 bytes, so don't accept more.
        @NotBlank @Size(min = 10, max = 72) String password,
        @NotBlank String staffNo,
        @NotNull role role) {

    /** Records print every field, so hide the password in case this ever reaches a log. */
    @Override
    public String toString() {
        return "CreateEmployeeRequest[username=" + username + ", role=" + role + "]";
    }
}
