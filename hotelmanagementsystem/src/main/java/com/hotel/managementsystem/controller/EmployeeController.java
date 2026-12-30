package com.hotel.managementsystem.controller;

import com.hotel.managementsystem.dto.CreateEmployeeRequest;
import com.hotel.managementsystem.dto.EmployeeResponse;
import com.hotel.managementsystem.security.StaffUser;
import com.hotel.managementsystem.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody CreateEmployeeRequest request,
                                   @AuthenticationPrincipal StaffUser user) {
        return employeeService.create(request, user.getCompanyId());
    }

    @GetMapping
    public List<EmployeeResponse> list(@AuthenticationPrincipal StaffUser user) {
        return employeeService.list(user.getCompanyId());
    }
}
