package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.PaymentResponse;
import com.hotel.managementsystem.dto.RecordPaymentRequest;
import com.hotel.managementsystem.security.StaffUser;
import com.hotel.managementsystem.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor

public class PaymentController {

    private final PaymentService paymentService;


    @PostMapping("/record")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse record(@Valid @RequestBody RecordPaymentRequest request,
                                  @AuthenticationPrincipal StaffUser user) {
        return paymentService.record(request, user.getCompanyId());
    }

    @PostMapping("/{id}/confirm")
    public PaymentResponse confirmTransfer(@PathVariable UUID id, @AuthenticationPrincipal StaffUser user) {
        return paymentService.confirmTransfer(id, user.getCompanyId());
    }

    @GetMapping("/list")
    public List<PaymentResponse> listForBooking(@RequestParam UUID bookingId, @AuthenticationPrincipal StaffUser user) {
        return paymentService.listForBooking(bookingId, user.getCompanyId());
    }
}
