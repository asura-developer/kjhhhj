package com.backend.tl1system_fwf_logistics_spring.app.village.repository;

import com.backend.tl1system_fwf_logistics_spring.app.village.model.Village;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface VillageRepository extends CrudRepository<Village, UUID> {

    @Query(
            value = "select * from village " +
                    "where village_id = :villageId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Village findByVillageIdActive(UUID villageId);

    @Query(
            value = "select count(village_id) from village " +
                    "where commune_id = :communeId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",

            nativeQuery = true
    )
    Integer countByCommuneId(UUID communeId);

    @Query(
            value = "select * from village " +
                    "where village_id = :villageId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Village findByVillageId(UUID villageId);
    @Query(
            value = "select * from village " +
                    "where village_code = :villageCode " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Village findByVillageCode(String villageCode);
    @Query(
            value = "select * from village " +
                    "where village_short_code = :villageShortCode " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Village findByVillageShortCode(String villageShortCode);
}
