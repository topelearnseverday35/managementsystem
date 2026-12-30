package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.SetupRequest;
import com.hotel.managementsystem.dto.EmployeeResponse;
import com.hotel.managementsystem.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/setup")
public class SetupController {

    private final EmployeeService employeeService;

    public SetupController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody SetupRequest request) {
        return employeeService.setup(request);
    }
}
