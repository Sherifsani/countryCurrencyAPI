package com.sherif.countryCurrency.repository;

import com.sherif.countryCurrency.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
    Country findByName(String countryName);
    List<Country> findByRegion(String region);
    List<Country> findByCurrencyCode(String currency);
    List<Country> findByRegionAndCurrencyCode(String region, String currency);
    List<Country> findTop5ByOrderByEstimatedGDPDesc();
}
