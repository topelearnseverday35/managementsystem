package com.hotel.managementsystem.service;

import com.hotel.managementsystem.dto.CreateCustomerRequest;
import com.hotel.managementsystem.dto.CustomerResponse;
import com.hotel.managementsystem.entity.Customer;
import com.hotel.managementsystem.entity.Person;
import com.hotel.managementsystem.entity.flagged;
import com.hotel.managementsystem.repository.CustomerRepository;
import com.hotel.managementsystem.repository.PersonRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PersonRepository personRepository;

    public CustomerService(CustomerRepository customerRepository, PersonRepository personRepository) {
        this.customerRepository = customerRepository;
        this.personRepository = personRepository;
    }

    @PreAuthorize("hasRole('receptionist')")
    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        Instant now = Instant.now();
        Person person = new Person();
        person.setFirstName(request.firstName());
        person.setMiddleName(request.middleName());
        person.setLastName(request.lastName());
        person.setEmail(request.email());
        person.setCreatedAt(now);
        person.setUpdatedAt(now);
        personRepository.save(person);

        Customer customer = new Customer();
        customer.setPersonId(person);
        customer.setPhone(request.phone());
        customer.setAddress(request.address());
        customer.setIdType(request.idType());
        customer.setIdNumber(request.idNumber());
        customer.setNationality(request.nationality());
        customer.setFlagged(flagged.no);
        try {
            // Customers aren't tied to a hotel, so there is no row to lock: the unique index decides.
            return CustomerResponse.from(customerRepository.saveAndFlush(customer));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A customer with this ID card already exists", e);
        }
    }

    /** Finds customers whose first name, last name or phone starts with q. */
    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public List<CustomerResponse> search(String q) {
        String text = q.replaceAll("[%_]", "").trim();   // LIKE wildcards would match everyone
        if (text.length() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type at least 2 characters");
        }
        return customerRepository.search(text).stream().map(CustomerResponse::from).toList();
    }

    @PreAuthorize("hasAnyRole('receptionist', 'manager', 'owner')")
    @Transactional(readOnly = true)
    public CustomerResponse get(UUID id) {
        return customerRepository.findById(id).map(CustomerResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
    }
}
