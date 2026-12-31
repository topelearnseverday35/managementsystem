package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.RoomType;

import java.util.UUID;

public record RoomTypeResponse(UUID id, String name, String description, String maxGuests) {

    public static RoomTypeResponse from(RoomType t) {
        return new RoomTypeResponse(t.getId(), t.getName(), t.getDescription(), t.getMaxguests());
    }
}
