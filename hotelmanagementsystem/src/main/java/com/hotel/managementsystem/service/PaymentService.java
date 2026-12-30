package com.hotel.managementsystem.service;

import com.hotel.managementsystem.dto.PaymentResponse;
import com.hotel.managementsystem.dto.RecordPaymentRequest;
import com.hotel.managementsystem.entity.Booking;
import com.hotel.managementsystem.entity.Payment;
import com.hotel.managementsystem.entity.Shift;
import com.hotel.managementsystem.entity.paymentKind;
import com.hotel.managementsystem.entity.paymentMethod;
import com.hotel.managementsystem.entity.paymentStatus;
import com.hotel.managementsystem.entity.shiftStatus;
import com.hotel.managementsystem.repository.BookingRepository;
import com.hotel.managementsystem.repository.PaymentRepository;
import com.hotel.managementsystem.repository.ShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final ShiftRepository shiftRepository;

    public PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository,
                          ShiftRepository shiftRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.shiftRepository = shiftRepository;
    }

    /**
     * 1. Lock the booking, then the shift. Always in that order, so two requests can't deadlock.
     * 2. Check the shift is still open and a refund doesn't exceed what was paid.
     * 3. Save. Both locks are released on commit.
     */
    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public PaymentResponse record(RecordPaymentRequest request, UUID companyId) {
        Booking booking = bookingRepository.findByIdForUpdate(request.bookingId())
                .filter(b -> b.getHotelId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        Shift shift = shiftRepository.findByIdForUpdate(request.shiftId())
                .filter(s -> s.getCompanyId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found"));
        if (shift.getShiftStatus() != shiftStatus.open) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Shift is closed");
        }
        boolean refund = request.kind() == paymentKind.Refund;
        if (refund && request.amount() > paymentRepository.netPaid(booking.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Refund is more than the amount paid");
        }

        Payment payment = new Payment();
        payment.setBookingId(booking);
        payment.setShift(shift);
        payment.setPaymentKind(request.kind());
        payment.setPaymentMethod(request.method());
        payment.setAmount(request.amount());
        payment.setReference(request.reference());
        // An incoming transfer counts only once someone has seen it arrive (confirmTransfer).
        payment.setPaymentStatus(!refund && request.method() == paymentMethod.Transfer
                ? paymentStatus.Pending : paymentStatus.Confirmed);
        return PaymentResponse.from(paymentRepository.save(payment));
    }

    /** The receptionist has seen the money arrive, so the transfer now counts as paid. */
    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public PaymentResponse confirmTransfer(UUID paymentId, UUID companyId) {
        // The role says WHAT you may do. This filter says WHOSE data you may do it to.
        // Another hotel's payment gets the same 404 as one that doesn't exist.
        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .filter(p -> p.getBookingId().getHotelId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (payment.getPaymentMethod() != paymentMethod.Transfer
                || payment.getPaymentStatus() != paymentStatus.Pending) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a pending transfer can be confirmed");
        }
        payment.setPaymentStatus(paymentStatus.Confirmed);
        return PaymentResponse.from(payment);
    }

    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public List<PaymentResponse> listForBooking(UUID bookingId, UUID companyId) {
        bookingRepository.findById(bookingId)
                .filter(b -> b.getHotelId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        return paymentRepository.findByBookingId_Id(bookingId).stream().map(PaymentResponse::from).toList();
    }

    /** For example the Pending transfers a receptionist still has to confirm. */
    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public List<PaymentResponse> listForShift(UUID shiftId, paymentStatus status, UUID companyId) {
        if (!shiftRepository.existsByIdAndCompanyId_Id(shiftId, companyId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found");
        }
        return paymentRepository.findByShift_IdAndPaymentStatus(shiftId, status).stream()
                .map(PaymentResponse::from).toList();
    }
}
