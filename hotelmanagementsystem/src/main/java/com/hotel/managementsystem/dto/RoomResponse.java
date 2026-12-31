package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.Room;
import com.hotel.managementsystem.entity.roomStatus;

import java.util.UUID;

public record RoomResponse(UUID id, UUID roomTypeId, String roomNo, String floorNo, roomStatus status) {

    public static RoomResponse from(Room r) {
        return new RoomResponse(r.getId(), r.getRoomTypeId().getId(), r.getRoomNo(), r.getFloorNo(), r.getRoomStatus());
    }
}
