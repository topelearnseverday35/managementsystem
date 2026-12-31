package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Shift;
import com.hotel.managementsystem.entity.shiftStatus;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.EntityGraph;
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
public interface ShiftRepository extends JpaRepository<Shift, UUID> {

//Current Shift
@EntityGraph(attributePaths = "employeeId")
    Optional<Shift> findFirstByCompanyId_IdAndShiftStatus(UUID companyId, shiftStatus shiftStatus);

    default Optional<Shift> findOpenShift(UUID companyId) {
        return findFirstByCompanyId_IdAndShiftStatus(companyId, shiftStatus.open);
    }

    boolean existsByIdAndCompanyId_Id(UUID id, UUID companyId);

    boolean existsByCompanyId_IdAndShiftStatus(UUID companyId, shiftStatus shiftStatus);

    // Locks the shift row while closing it, so no payment slips in mid-count. //
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @Query("select s from Shift s where s.id = :id")
    Optional<Shift> findByIdForUpdate(@Param("id") UUID id);

    /** One receptionist's shifts, newest first. */
    List<Shift> findByEmployeeId_IdOrderByStartedAtDesc(UUID employeeId);
}
