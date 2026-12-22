package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Employee;
import com.hotel.managementsystem.entity.role;
import com.hotel.managementsystem.entity.status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    @EntityGraph(attributePaths = "personid")
    Optional<Employee> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<Employee> findByEmployeeId(long employeeId);

    Optional<Employee> findByStaffNo(String staffNo);

    /** e.g. all active receptionists. */
    @EntityGraph(attributePaths = "personid")
    List<Employee> findByRolesAndStatus(role roles, status status);
}
