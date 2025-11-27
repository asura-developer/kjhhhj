package com.backend.tl1system_fwf_logistics_spring.app.province.repository;

import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProvinceRepository extends CrudRepository<Province, UUID> {

    @Query(
            value = "select * from province " +
                    "where province_id = :provinceId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",

            nativeQuery = true
    )
    Province findByProvinceIdActive(UUID provinceId);
    @Query(
            value = "select count(province_id) from province " +
                    "where country_id = :countryId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",

            nativeQuery = true
    )
    Integer countByCountryId(UUID countryId);


    @Query(
            value = "select * from province " +
                    "where province_id = :provinceId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Province findByProvinceId(UUID provinceId);

    @Query(
            value = "select * from province " +
                    "where province_code = :provinceCode " +
                    "and deleted_status = 0",
              nativeQuery = true
    )
    Province findByProvinceCode(String provinceCode);


    @Query(
            value = "select * from province " +
                    "where province_short_code = :provinceShortCode " +
                    "and deleted_status = 0",
              nativeQuery = true
    )
    Province findByProvinceShortCode(String provinceShortCode);
}
