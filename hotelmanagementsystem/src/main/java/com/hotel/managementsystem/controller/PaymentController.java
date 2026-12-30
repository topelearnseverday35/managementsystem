package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.PaymentResponse;
import com.hotel.managementsystem.dto.RecordPaymentRequest;
import com.hotel.managementsystem.security.StaffUser;
import com.hotel.managementsystem.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse record(@Valid @RequestBody RecordPaymentRequest request,
                                  @AuthenticationPrincipal StaffUser user) {
        return paymentService.record(request, user.getCompanyId());
    }

    @PostMapping("/{id}/confirm")
    public PaymentResponse confirmTransfer(@PathVariable UUID id, @AuthenticationPrincipal StaffUser user) {
        return paymentService.confirmTransfer(id, user.getCompanyId());
    }

    @GetMapping
    public List<PaymentResponse> listForBooking(@RequestParam UUID bookingId, @AuthenticationPrincipal StaffUser user) {
        return paymentService.listForBooking(bookingId, user.getCompanyId());
    }
}
