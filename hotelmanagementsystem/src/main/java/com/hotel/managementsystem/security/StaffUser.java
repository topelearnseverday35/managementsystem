package com.hotel.managementsystem.security;

import com.hotel.managementsystem.entity.Employee;
import com.hotel.managementsystem.entity.status;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

import java.util.UUID;

public class StaffUser extends User {

    private final UUID employeeId;
    private final UUID companyId;

    public StaffUser(Employee e) {
        super(e.getUsername(), e.getPassword(),
                e.getStatus() == status.active,   // suspended and inactive staff can't log in
                true, true, true,
                AuthorityUtils.createAuthorityList("ROLE_" + e.getRoles().name()));
        this.employeeId = e.getId();
        this.companyId = e.getCompany().getId();
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public UUID getCompanyId() {
        return companyId;
    }
}
