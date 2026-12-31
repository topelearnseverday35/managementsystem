package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.SetupRequest;
import com.hotel.managementsystem.dto.EmployeeResponse;
import com.hotel.managementsystem.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/setup")
@RequiredArgsConstructor

public class SetupController {

    private final EmployeeService employeeService;


    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody SetupRequest request) {
        return employeeService.setup(request);
    }
}
