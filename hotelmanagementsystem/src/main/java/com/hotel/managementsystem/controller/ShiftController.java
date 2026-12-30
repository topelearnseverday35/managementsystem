package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.CloseShiftRequest;
import com.hotel.managementsystem.dto.OpenShiftRequest;
import com.hotel.managementsystem.dto.PaymentResponse;
import com.hotel.managementsystem.dto.ShiftResponse;
import com.hotel.managementsystem.entity.paymentStatus;
import com.hotel.managementsystem.security.StaffUser;
import com.hotel.managementsystem.service.PaymentService;
import com.hotel.managementsystem.service.ShiftService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/shifts")
public class ShiftController {

    private final ShiftService shiftService;
    private final PaymentService paymentService;

    public ShiftController(ShiftService shiftService, PaymentService paymentService) {
        this.shiftService = shiftService;
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShiftResponse open(@Valid @RequestBody OpenShiftRequest request, @AuthenticationPrincipal StaffUser user) {
        return shiftService.open(request, user.getEmployeeId(), user.getCompanyId());
    }

    @PostMapping("/{id}/close")
    public ShiftResponse close(@PathVariable UUID id, @Valid @RequestBody CloseShiftRequest request,
                               @AuthenticationPrincipal StaffUser user) {
        return shiftService.close(id, request, user.getCompanyId());
    }

    @GetMapping("/current")
    public ShiftResponse current(@AuthenticationPrincipal StaffUser user) {
        return shiftService.current(user.getCompanyId());
    }

    @GetMapping("/{id}")
    public ShiftResponse get(@PathVariable UUID id, @AuthenticationPrincipal StaffUser user) {
        return shiftService.get(id, user.getCompanyId());
    }

    @GetMapping("/{id}/payments")
    public List<PaymentResponse> payments(@PathVariable UUID id, @RequestParam(defaultValue = "Pending") paymentStatus status,
                                          @AuthenticationPrincipal StaffUser user) {
        return paymentService.listForShift(id, status, user.getCompanyId());
    }
}
