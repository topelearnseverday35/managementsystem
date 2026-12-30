package com.hotel.managementsystem.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.transaction.TransactionAwareCacheManagerProxy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Inside a transaction, cache changes wait for the commit. Otherwise @CacheEvict clears the cache while
     * the old price is still what everyone else reads, and another request can put it straight back.
     * After a rollback nothing is cleared or stored.
     */
    @Bean
    CacheManager cacheManager(@Value("${spring.cache.caffeine.spec}") String spec) {
        CaffeineCacheManager caffeine = new CaffeineCacheManager("rates", "roomTypes");
        caffeine.setCacheSpecification(spec);
        return new TransactionAwareCacheManagerProxy(caffeine);
    }
}
