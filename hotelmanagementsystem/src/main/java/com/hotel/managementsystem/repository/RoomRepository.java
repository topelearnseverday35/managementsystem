package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Room;
import com.hotel.managementsystem.entity.roomStatus;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {

    // Pessimistic lock application

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") UUID id);

    @EntityGraph(attributePaths = "roomTypeId")
    List<Room> findByHotelCompanyId_IdOrderByRoomNo(UUID companyId);

    // Uses idx_room_company_status. */
    @EntityGraph(attributePaths = "roomTypeId")
    List<Room> findByHotelCompanyId_IdAndRoomStatusOrderByRoomNo(UUID companyId, roomStatus roomStatus);

    long countByHotelCompanyId_IdAndRoomStatus(UUID companyId, roomStatus roomStatus);

    Optional<Room> findByHotelCompanyId_IdAndRoomNo(UUID companyId, String roomNo);

    @Query("""
            select r from Room r
            where r.hotelCompanyId.id = :companyId and r.roomTypeId.id = :roomTypeId
              and r.roomStatus <> com.hotel.managementsystem.entity.roomStatus.OutOfService
              and not exists (
                  select 1 from Booking b
                  where b.room = r and b.checkIn < :checkOut and b.checkOut > :checkIn
                    and b.bookingStatus in (com.hotel.managementsystem.entity.bookingStatus.reserved,
                                            com.hotel.managementsystem.entity.bookingStatus.checked_in))
            order by r.roomNo
            """)
    List<Room> findFreeRooms(@Param("companyId") UUID companyId, @Param("roomTypeId") UUID roomTypeId,
                             @Param("checkIn") Instant checkIn, @Param("checkOut") Instant checkOut);
}
