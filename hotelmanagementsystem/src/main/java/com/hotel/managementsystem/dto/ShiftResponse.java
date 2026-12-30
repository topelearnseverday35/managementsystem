package com.hotel.managementsystem.dto;

import com.hotel.managementsystem.entity.Shift;
import com.hotel.managementsystem.entity.shiftStatus;

import java.util.UUID;

/** Amounts are in kobo. A closingCash below expectedCash means the drawer is short. */
public record ShiftResponse(UUID id, shiftStatus status, long openingCash, long expectedCash, long closingCash) {

    public static ShiftResponse from(Shift s) {
        return new ShiftResponse(s.getId(), s.getShiftStatus(), s.getOpeningCash(), s.getExpectedCash(), s.getClosingCash());
    }
}
