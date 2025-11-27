package com.backend.tl1system_fwf_logistics_spring.app.checkPoint.repository;

import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.model.CheckPoint;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CheckPointRepository extends CrudRepository<CheckPoint, UUID> {

    @Query(
            value = "select * from check_point " +
                    "where check_point_id = :checkPointId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CheckPoint findByCheckPointId(UUID checkPointId);

    @Query(
            value = "select * from check_point " +
                    "where check_point_id = :checkPointId " +
                    "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CheckPoint findByCheckPointIdActive(UUID checkPointId);

    @Query(
            value = "select * from check_point " +
                    "where check_point_code = :checkPointCode ",
            nativeQuery = true
    )
    CheckPoint findByCheckPointCode(String checkPointCode);

    @Query(
            value = "select * from check_point " +
                    "where check_point_code in (:checkPointCodes) ",
            nativeQuery = true
    )
    List<CheckPoint> findByCheckPointCode(List<String> checkPointCodes);
}
