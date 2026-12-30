package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.CreateRoomTypeRequest;
import com.hotel.managementsystem.dto.RoomTypeResponse;
import com.hotel.managementsystem.security.StaffUser;
import com.hotel.managementsystem.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-types")
public class RoomTypeController {

    private final RoomService roomService;

    public RoomTypeController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomTypeResponse create(@Valid @RequestBody CreateRoomTypeRequest request, @AuthenticationPrincipal StaffUser user) {
        return roomService.createRoomType(request, user.getCompanyId());
    }

    @GetMapping
    public List<RoomTypeResponse> list(@AuthenticationPrincipal StaffUser user) {
        return roomService.listRoomTypes(user.getCompanyId());
    }
}
