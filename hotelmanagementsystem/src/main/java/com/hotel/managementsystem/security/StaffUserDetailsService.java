package com.hotel.managementsystem.security;

import com.hotel.managementsystem.repository.EmployeeRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StaffUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    public StaffUserDetailsService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return employeeRepository.findByUsername(username)
                .map(StaffUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("No such user"));
    }
}
