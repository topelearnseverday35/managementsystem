package com.hotel.managementsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank @Size(max = 100) String firstName,
        @Size(max = 100) String middleName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(max = 255) String phone,
        @NotBlank @Size(max = 255) String address,
        @NotBlank @Size(max = 100) String idType,
        @NotBlank @Size(max = 100) String idNumber,
        @Size(max = 100) String nationality) {
}
