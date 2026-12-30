package com.hotel.managementsystem.service;

import com.hotel.managementsystem.dto.CreateEmployeeRequest;
import com.hotel.managementsystem.dto.EmployeeResponse;
import com.hotel.managementsystem.dto.SetupRequest;
import com.hotel.managementsystem.entity.Company;
import com.hotel.managementsystem.entity.Employee;
import com.hotel.managementsystem.entity.Person;
import com.hotel.managementsystem.entity.role;
import com.hotel.managementsystem.entity.status;
import com.hotel.managementsystem.repository.CompanyRepository;
import com.hotel.managementsystem.repository.EmployeeRepository;
import com.hotel.managementsystem.repository.PersonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PersonRepository personRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository, PersonRepository personRepository,
                           CompanyRepository companyRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.personRepository = personRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates the first hotel and its owner. Needs no login, so it refuses as soon as any employee exists.
     * The lock makes a second setup wait for the first to commit, and then see its owner.
     */
    @Transactional
    public EmployeeResponse setup(SetupRequest request) {
        employeeRepository.lockSetup();
        if (employeeRepository.count() > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already set up");
        }
        Company company = new Company();
        company.setCompanyName(request.companyName());
        company.setCompanyPhone(request.companyPhone());
        company.setCompanyEmail(request.companyEmail());
        company.setCreatedAt(Instant.now());
        companyRepository.save(company);
        return save(new CreateEmployeeRequest(request.firstName(), request.lastName(), request.email(),
                request.username(), request.password(), request.staffNo(), role.owner), company);
    }

    /** companyId comes from the logged-in owner, never from the request, so staff land in the right hotel. */
    @PreAuthorize("hasRole('owner')")
    @Transactional
    public EmployeeResponse create(CreateEmployeeRequest request, UUID companyId) {
        if (employeeRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        return save(request, companyRepository.getReferenceById(companyId));
    }

    private EmployeeResponse save(CreateEmployeeRequest request, Company company) {
        Instant now = Instant.now();

        Person person = new Person();
        person.setFirstName(request.firstName());
        person.setLastName(request.lastName());
        person.setEmail(request.email());
        person.setCreatedAt(now);
        person.setUpdatedAt(now);
        personRepository.save(person);

        Employee employee = new Employee();
        employee.setPersonid(person);
        employee.setCompany(company);
        employee.setUsername(request.username());
        employee.setPassword(passwordEncoder.encode(request.password()));   // store the hash only
        employee.setStaffNo(request.staffNo());
        employee.setRoles(request.role());
        employee.setStatus(status.active);
        employee.setCreatedAt(now);
        employee.setUpdatedAt(now);
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @PreAuthorize("hasAnyRole('owner', 'manager', 'hr')")
    @Transactional(readOnly = true)
    public List<EmployeeResponse> list(UUID companyId) {
        return employeeRepository.findByCompany_IdOrderByUsername(companyId).stream().map(EmployeeResponse::from).toList();
    }
}
