package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyRepository extends JpaRepository<Company, UUID> {

    Optional<Company> findByCompanyId(long companyId);

    Optional<Company> findByCompanyEmail(String companyEmail);
}
