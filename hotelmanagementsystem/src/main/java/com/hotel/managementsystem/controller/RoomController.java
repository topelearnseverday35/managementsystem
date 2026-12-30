package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.CreateRoomRequest;
import com.hotel.managementsystem.dto.RoomResponse;
import com.hotel.managementsystem.entity.roomStatus;
import com.hotel.managementsystem.security.StaffUser;
import com.hotel.managementsystem.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody CreateRoomRequest request, @AuthenticationPrincipal StaffUser user) {
        return roomService.createRoom(request, user.getCompanyId());
    }

    @GetMapping
    public List<RoomResponse> list(@RequestParam(required = false) roomStatus status, @AuthenticationPrincipal StaffUser user) {
        return roomService.listRooms(status, user.getCompanyId());
    }

    @GetMapping("/free")
    public List<RoomResponse> free(@RequestParam UUID roomTypeId, @RequestParam Instant checkIn,
                                   @RequestParam Instant checkOut, @AuthenticationPrincipal StaffUser user) {
        return roomService.freeRooms(roomTypeId, checkIn, checkOut, user.getCompanyId());
    }

    @GetMapping("/{id}")
    public RoomResponse get(@PathVariable UUID id, @AuthenticationPrincipal StaffUser user) {
        return roomService.getRoom(id, user.getCompanyId());
    }

    @PostMapping("/{id}/clean")
    public RoomResponse markClean(@PathVariable UUID id, @AuthenticationPrincipal StaffUser user) {
        return roomService.markClean(id, user.getCompanyId());
    }
}
