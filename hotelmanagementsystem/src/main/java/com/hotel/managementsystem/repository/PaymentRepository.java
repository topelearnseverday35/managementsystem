package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Payment;
import com.hotel.managementsystem.entity.paymentMethod;
import com.hotel.managementsystem.entity.paymentStatus;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    /** Locks the payment until commit, so it can only be confirmed once. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @Query("select p from Payment p where p.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") UUID id);

    List<Payment> findByBookingId_Id(UUID bookingId);

    @Query("""
            select coalesce(sum(case when p.paymentKind = com.hotel.managementsystem.entity.paymentKind.Refund
                                     then -p.Amount else p.Amount end), 0)
            from Payment p
            where p.bookingId.id = :bookingId
              and p.paymentStatus = com.hotel.managementsystem.entity.paymentStatus.Confirmed
            """)
    long netPaid(@Param("bookingId") UUID bookingId);

    /** Net confirmed money taken on a shift by one method, e.g. Cash, for the handover count. */
    @Query("""
            select coalesce(sum(case when p.paymentKind = com.hotel.managementsystem.entity.paymentKind.Refund
                                     then -p.Amount else p.Amount end), 0)
            from Payment p
            where p.shift.id = :shiftId and p.paymentMethod = :method
              and p.paymentStatus = com.hotel.managementsystem.entity.paymentStatus.Confirmed
            """)
    long netTakings(@Param("shiftId") UUID shiftId, @Param("method") paymentMethod method);

    /** Transfers waiting for the receptionist to confirm, e.g. (shiftId, Pending). */
    List<Payment> findByShift_IdAndPaymentStatus(UUID shiftId, paymentStatus paymentStatus);
}
