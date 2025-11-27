package com.backend.tl1system_fwf_logistics_spring.app.district.repository;

import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DistrictRepository extends CrudRepository<District, UUID> {

 @Query(
         value = "select * from district " +
                 "where district_id = :districtId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",
         nativeQuery = true
 )
 District findByDistrictIdActive(UUID districtId);

 @Query(
         value = "select count(district_id) from district " +
                 "where province_id = :provinceId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",

         nativeQuery = true
 )
 Integer countByProvinceId(UUID provinceId);


 @Query(
            value = "select * from district " +
                    "where district_id = :districtId " +
                    "and deleted_status = 0",
            nativeQuery = true
 )
 District findByDistrictId(UUID districtId);

 @Query(
         value = "select * from district " +
                 "where district_code = :districtCode " +
                 "and deleted_status = 0",
         nativeQuery = true
 )
 District findByDistrictCode(String districtCode);

 @Query(
            value = "select * from district " +
                    "where district_short_code = :districtShortCode " +
                    "and deleted_status = 0",
            nativeQuery = true
 )
 District findByDistrictShortCode(String districtShortCode);
}
