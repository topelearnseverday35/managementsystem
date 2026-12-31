package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.RoomType;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;



@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, UUID> {

    boolean existsByIdAndCompanyId_Id(UUID id, UUID companyId);

    @Cacheable(cacheNames = "roomTypes", key = "#companyId")
    List<RoomType> findByCompanyId_IdOrderByName(UUID companyId);

    @Override
    @CacheEvict(cacheNames = "roomTypes", allEntries = true)
    <S extends RoomType> S save(S roomType);

    @Override
    @CacheEvict(cacheNames = "roomTypes", allEntries = true)
    void delete(RoomType roomType);
}

//room type caching
