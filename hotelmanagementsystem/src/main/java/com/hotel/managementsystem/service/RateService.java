package com.hotel.managementsystem.service;

import com.hotel.managementsystem.dto.CreateRateRequest;
import com.hotel.managementsystem.dto.RateResponse;
import com.hotel.managementsystem.entity.Rate;
import com.hotel.managementsystem.entity.isActive;
import com.hotel.managementsystem.entity.rateType;
import com.hotel.managementsystem.repository.RateRepository;
import com.hotel.managementsystem.repository.RoomTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class RateService {

    private final RateRepository rateRepository;
    private final RoomTypeRepository roomTypeRepository;

    public RateService(RateRepository rateRepository, RoomTypeRepository roomTypeRepository) {
        this.rateRepository = rateRepository;
        this.roomTypeRepository = roomTypeRepository;
    }

    @PreAuthorize("hasRole('owner')")
    @Transactional
    public RateResponse create(CreateRateRequest request, UUID companyId) {
        if ((request.type() == rateType.hourly) != (request.blockHours() != null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "blockHours is required for hourly rates only");
        }
        if (request.validFrom() != null && request.validTo() != null && request.validTo().isBefore(request.validFrom())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "validTo is before validFrom");
        }
        if (!roomTypeRepository.existsByIdAndCompanyId_Id(request.roomTypeId(), companyId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room type not found");
        }
        Rate rate = new Rate();
        rate.setRoomTypeId(roomTypeRepository.getReferenceById(request.roomTypeId()));
        rate.setRateType(request.type());
        rate.setPrice(request.price());
        rate.setBlockHours(request.blockHours());
        rate.setValidFrom(startOfDay(request.validFrom()));
        rate.setValidTo(startOfDay(request.validTo()));
        rate.setIsActive(isActive.YES);
        return RateResponse.from(rateRepository.save(rate));
    }

    /** Same day boundary BookingService uses when it looks a rate up. */
    private static Date startOfDay(LocalDate day) {
        return day == null ? null : Date.from(day.atStartOfDay(BookingService.HOTEL_ZONE).toInstant());
    }

    @PreAuthorize("hasRole('owner')")
    @Transactional
    public RateResponse changePrice(UUID rateId, long price, UUID companyId) {
        Rate rate = rateRepository.findById(rateId)
                .filter(r -> r.getRoomTypeId().getCompanyId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        rate.setPrice(price);
        return RateResponse.from(rateRepository.save(rate));   // save() also clears the rates cache, once this commits
    }

    @Transactional(readOnly = true)
    public List<RateResponse> list(UUID roomTypeId, UUID companyId) {
        if (!roomTypeRepository.existsByIdAndCompanyId_Id(roomTypeId, companyId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room type not found");
        }
        return rateRepository.findByRoomTypeId_IdOrderByRateTypeAscBlockHoursAscValidFromAsc(roomTypeId).stream()
                .map(RateResponse::from).toList();
    }
}
