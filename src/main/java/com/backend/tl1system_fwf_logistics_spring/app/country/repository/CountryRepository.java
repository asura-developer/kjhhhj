package com.backend.tl1system_fwf_logistics_spring.app.country.repository;

import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CountryRepository extends CrudRepository<Country, UUID> {

    @Query(
         value = "select * from country " +
                 "where country_id = :countryId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",
         nativeQuery = true
    )
    Country findByCountryIdActive(UUID countryId);

    @Query(
            value = "select * from country " +
                    "where country_id = :countryId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Country findByCountryId(UUID countryId);

    @Query(
         value = "select * from country " +
                 "where country_code = :countryCode " +
                 "and deleted_status = 0",
         nativeQuery = true
    )
    Country findByCountryCode(String countryCode);

    @Query(
            value = "select * from country " +
                    "where country_short_code = :countryShortCode " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Country findByCountryShortCode(String countryShortCode);
}
