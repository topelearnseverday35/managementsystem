package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.BookingResponse;
import com.hotel.managementsystem.dto.CancelBookingRequest;
import com.hotel.managementsystem.dto.CreateBookingRequest;
import com.hotel.managementsystem.entity.bookingStatus;
import com.hotel.managementsystem.security.StaffUser;
import com.hotel.managementsystem.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request,
                                  @AuthenticationPrincipal StaffUser user) {
        return bookingService.createBooking(request, user.getCompanyId());
    }

    @GetMapping
    public List<BookingResponse> list(@RequestParam(defaultValue = "reserved") bookingStatus status,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                      @AuthenticationPrincipal StaffUser user) {
        return bookingService.list(status, from, to, user.getCompanyId());
    }

    @GetMapping("/departures")
    public List<BookingResponse> departures(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                            @AuthenticationPrincipal StaffUser user) {
        return bookingService.departures(date, user.getCompanyId());
    }

    @GetMapping("/{id}")
    public BookingResponse get(@PathVariable UUID id, @AuthenticationPrincipal StaffUser user) {
        return bookingService.get(id, user.getCompanyId());
    }

    @PostMapping("/{id}/check-in")
    public BookingResponse checkIn(@PathVariable UUID id, @AuthenticationPrincipal StaffUser user) {
        return bookingService.checkIn(id, user.getCompanyId());
    }

    @PostMapping("/{id}/check-out")
    public BookingResponse checkOut(@PathVariable UUID id, @AuthenticationPrincipal StaffUser user) {
        return bookingService.checkOut(id, user.getCompanyId());
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable UUID id, @Valid @RequestBody CancelBookingRequest request,
                                  @AuthenticationPrincipal StaffUser user) {
        return bookingService.cancel(id, request, user.getCompanyId());
    }
}
