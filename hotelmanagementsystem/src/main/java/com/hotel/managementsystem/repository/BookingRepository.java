package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Booking;
import com.hotel.managementsystem.entity.bookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {


    @Query("""
            select count(b) > 0 from Booking b
            where b.room.id = :roomId
              and b.checkIn < :checkOut and b.checkOut > :checkIn
              and b.bookingStatus in (com.hotel.managementsystem.entity.bookingStatus.reserved,
                                      com.hotel.managementsystem.entity.bookingStatus.checked_in)
            """)
    boolean existsOverlap(@Param("roomId") UUID roomId, @Param("checkIn") Instant checkIn,
                          @Param("checkOut") Instant checkOut);

    List<Booking> findByCustomerId_IdOrderByCheckInDesc(UUID customerId);

    @EntityGraph(attributePaths = {"customerId", "room"})
    List<Booking> findByHotelId_IdAndBookingStatusAndCheckInBetweenOrderByCheckIn(
            UUID companyId, bookingStatus bookingStatus, Instant from, Instant to);

    @EntityGraph(attributePaths = {"customerId", "room"})
    List<Booking> findByHotelId_IdAndBookingStatusAndCheckOutBeforeOrderByCheckOut(
            UUID companyId, bookingStatus bookingStatus, Instant to);

    @EntityGraph(attributePaths = "customerId")
    List<Booking> findByRoom_IdAndBookingStatus(UUID roomId, bookingStatus bookingStatus);

    List<Booking> findByShift_Id(UUID shiftId);
}
