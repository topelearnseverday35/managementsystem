package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BranchRepository extends JpaRepository<Branch, UUID> {

    List<Branch> findByCompany_Id(UUID companyId);

    Optional<Branch> findByBranchId(String branchId);
}
