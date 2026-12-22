package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PersonRepository extends JpaRepository<Person, UUID> {

    Optional<Person> findByPersonId(long personId);

    Optional<Person> findByEmail(String email);
}
