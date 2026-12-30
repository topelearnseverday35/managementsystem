package com.hotel.managementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateRoomRequest(
        @NotNull UUID roomTypeId,
        @NotBlank @Size(max = 255) String roomNo,
        @Size(max = 255) String floorNo,
        @Size(max = 255) String notes) {
}
