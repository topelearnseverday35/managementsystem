package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Customer;
import com.hotel.managementsystem.entity.flagged;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    Optional<Customer> findByCustomerId(long customerId);

    //Index customer phone search
    @EntityGraph(attributePaths = "personId")
    List<Customer> findByPhone(String phone);

    // Index customer id cards
    @EntityGraph(attributePaths = "personId")
    Optional<Customer> findByIdTypeAndIdNumber(String idType, String idNumber);

    List<Customer> findByFlagged(flagged flagged);

    /** Front-desk search box: first name, last name or phone. */
    @Query("""
            select c from Customer c join fetch c.personId p
            where lower(p.firstName) like lower(concat(:q, '%'))
               or lower(p.lastName)  like lower(concat(:q, '%'))
               or c.phone like concat(:q, '%')
            order by p.lastName, p.firstName
            """)
    List<Customer> search(@Param("q") String q);
}
