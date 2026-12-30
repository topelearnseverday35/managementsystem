package com.hotel.managementsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The first hotel and its owner. */
public record SetupRequest(
        @NotBlank @Size(max = 255) String companyName,
        @Size(max = 255) String companyPhone,
        @Email @Size(max = 255) String companyEmail,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(max = 100) String username,
        // Same limits as CreateEmployeeRequest.
        @NotBlank @Size(min = 10, max = 72) String password,
        @NotBlank String staffNo) {

    /** Hides the password in case this ever reaches a log. */
    @Override
    public String toString() {
        return "SetupRequest[companyName=" + companyName + ", username=" + username + "]";
    }
}
