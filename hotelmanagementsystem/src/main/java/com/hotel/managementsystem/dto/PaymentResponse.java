package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.Payment;
import com.hotel.managementsystem.entity.paymentKind;
import com.hotel.managementsystem.entity.paymentMethod;
import com.hotel.managementsystem.entity.paymentStatus;

import java.util.UUID;

public record PaymentResponse(UUID id, long amount, paymentMethod method, paymentStatus status, String reference,
                              paymentKind kind) {

    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getId(), p.getAmount(), p.getPaymentMethod(), p.getPaymentStatus(), p.getReference(),
                p.getPaymentKind());
    }
}
