package com.backend.tl1system_fwf_logistics_spring.app.approachStatus.repository;

import com.backend.tl1system_fwf_logistics_spring.app.approachStatus.model.ApproachStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ApproachStatusRepository extends CrudRepository<ApproachStatus, UUID> {
   @Query(
           value = "select * from approach_status " +
                   "where approach_status_code = :approachStatusCode ",
           nativeQuery = true
   )
   ApproachStatus findByApproachStatusCode(String approachStatusCode);

   @Query(
           value = "select * from approach_status " +
                   "where approach_status_id = :approachStatusId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   ApproachStatus findByApproachStatusId(UUID approachStatusId);
}
