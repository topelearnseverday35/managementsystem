package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.Rate;
import com.hotel.managementsystem.entity.isActive;
import com.hotel.managementsystem.entity.rateType;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;

public record RateResponse(UUID id, rateType type, long price, Integer blockHours,
                           LocalDate validFrom, LocalDate validTo, boolean active) {

    public static RateResponse from(Rate r) {
        return new RateResponse(r.getId(), r.getRateType(), r.getPrice(), r.getBlockHours(),
                day(r.getValidFrom()), day(r.getValidTo()), r.getIsActive() == isActive.YES);
    }

    private static LocalDate day(Date d) {
        return d == null ? null : LocalDate.ofInstant(d.toInstant(), ZoneId.of("Africa/Lagos"));
    }
}
