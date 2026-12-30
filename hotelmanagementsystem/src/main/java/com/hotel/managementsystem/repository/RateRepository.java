package com.hotel.managementsystem.repository;

import com.hotel.managementsystem.entity.Rate;
import com.hotel.managementsystem.entity.rateType;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.UUID;

//Room Type caching

@Repository
public interface RateRepository extends JpaRepository<Rate, UUID> {

    String ACTIVE_RATES = """
            select r from Rate r
            where r.roomTypeId.id = :roomTypeId and r.rateType = :type
              and r.isActive = com.hotel.managementsystem.entity.isActive.YES
              and (r.validFrom is null or r.validFrom <= :day)
              and (r.validTo is null or r.validTo >= :day)
            order by r.blockHours
            """;

    List<Rate> findByRoomTypeId_IdOrderByRateTypeAscBlockHoursAscValidFromAsc(UUID roomTypeId);

    Rate findByRateId(long rateId);


    //Cache application
    @Cacheable(cacheNames = "rates", key = "#roomTypeId + ':' + #type + ':' + #day.time")
    @Query(ACTIVE_RATES)
    List<Rate> findActive(@Param("roomTypeId") UUID roomTypeId, @Param("type") rateType type,
                          @Param("day") Date day);

    /** Straight from the database, for charging money: the cache can briefly hold an old price. */
    @Query(ACTIVE_RATES)
    List<Rate> findActiveForPricing(@Param("roomTypeId") UUID roomTypeId, @Param("type") rateType type,
                                    @Param("day") Date day);

    @Override
    @CacheEvict(cacheNames = "rates", allEntries = true)
    <S extends Rate> S save(S rate);

    @Override
    @CacheEvict(cacheNames = "rates", allEntries = true)
    void delete(Rate rate);
}
