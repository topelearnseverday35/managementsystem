package com.hotel.managementsystem.service;

import com.hotel.managementsystem.dto.CloseShiftRequest;
import com.hotel.managementsystem.dto.OpenShiftRequest;
import com.hotel.managementsystem.dto.ShiftResponse;
import com.hotel.managementsystem.entity.Company;
import com.hotel.managementsystem.entity.Shift;
import com.hotel.managementsystem.entity.paymentMethod;
import com.hotel.managementsystem.entity.shiftStatus;
import com.hotel.managementsystem.repository.CompanyRepository;
import com.hotel.managementsystem.repository.EmployeeRepository;
import com.hotel.managementsystem.repository.PaymentRepository;
import com.hotel.managementsystem.repository.ShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final PaymentRepository paymentRepository;
    private final CompanyRepository companyRepository;
    private final EmployeeRepository employeeRepository;

    public ShiftService(ShiftRepository shiftRepository, PaymentRepository paymentRepository,
                        CompanyRepository companyRepository, EmployeeRepository employeeRepository) {
        this.shiftRepository = shiftRepository;
        this.paymentRepository = paymentRepository;
        this.companyRepository = companyRepository;
        this.employeeRepository = employeeRepository;
    }

    /** Opens a shift for the logged-in receptionist. Locks the hotel, so it can only have one open shift. */
    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public ShiftResponse open(OpenShiftRequest request, UUID employeeId, UUID companyId) {
        Company company = companyRepository.findByIdForUpdate(companyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (shiftRepository.existsByCompanyId_IdAndShiftStatus(companyId, shiftStatus.open)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another shift is still open");
        }
        Shift shift = new Shift();
        shift.setCompanyId(company);
        shift.setEmployeeId(employeeRepository.getReferenceById(employeeId));
        shift.setStartedAt(Instant.now());
        shift.setOpeningCash(request.openingCash());
        shift.setShiftStatus(shiftStatus.open);
        return ShiftResponse.from(shiftRepository.save(shift));
    }

    /**
     * 1. Lock the shift row. PaymentService.record locks the same row, so a payment being saved
     *    finishes first and is counted; one that arrives later waits, then finds the shift closed.
     * 2. Check it is still open, and add up the cash.
     * 3. Save. The lock is released on commit.
     */
    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public ShiftResponse close(UUID shiftId, CloseShiftRequest request, UUID companyId) {
        Shift shift = shiftRepository.findByIdForUpdate(shiftId)
                .filter(s -> s.getCompanyId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (shift.getShiftStatus() != shiftStatus.open) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Shift is already closed");
        }
        shift.setExpectedCash(shift.getOpeningCash() + paymentRepository.netTakings(shiftId, paymentMethod.Cash));
        shift.setClosingCash(request.closingCash());
        shift.setHandoverNote(request.handoverNote());
        shift.setShiftStatus(shiftStatus.closed);
        return ShiftResponse.from(shiftRepository.save(shift));
    }

    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public ShiftResponse current(UUID companyId) {
        return shiftRepository.findOpenShift(companyId).map(ShiftResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No shift is open"));
    }

    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public ShiftResponse get(UUID shiftId, UUID companyId) {
        return shiftRepository.findById(shiftId)
                .filter(s -> s.getCompanyId().getId().equals(companyId))
                .map(ShiftResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found"));
    }
}
