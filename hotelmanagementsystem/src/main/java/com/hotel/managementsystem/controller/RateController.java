package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.ChangePriceRequest;
import com.hotel.managementsystem.dto.CreateRateRequest;
import com.hotel.managementsystem.dto.RateResponse;
import com.hotel.managementsystem.security.StaffUser;
import com.hotel.managementsystem.service.RateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rates")
public class RateController {

    private final RateService rateService;

    public RateController(RateService rateService) {
        this.rateService = rateService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RateResponse create(@Valid @RequestBody CreateRateRequest request, @AuthenticationPrincipal StaffUser user) {
        return rateService.create(request, user.getCompanyId());
    }

    @PutMapping("/{id}/price")
    public RateResponse changePrice(@PathVariable UUID id, @Valid @RequestBody ChangePriceRequest request,
                                    @AuthenticationPrincipal StaffUser user) {
        return rateService.changePrice(id, request.price(), user.getCompanyId());
    }

    @GetMapping
    public List<RateResponse> list(@RequestParam UUID roomTypeId, @AuthenticationPrincipal StaffUser user) {
        return rateService.list(roomTypeId, user.getCompanyId());
    }
}
