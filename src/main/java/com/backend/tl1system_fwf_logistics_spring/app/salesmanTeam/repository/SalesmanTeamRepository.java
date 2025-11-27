package com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository;

import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface SalesmanTeamRepository extends CrudRepository<SalesmanTeam, UUID> {

   @Query(
           value = "select * from salesman_team " +
                   "where salesman_team_id = :salesmanTeamId ",
           nativeQuery = true
   )
   SalesmanTeam findBySalesmanTeamId(UUID salesmanTeamId);

   @Query(
           value = "select * from salesman_team " +
                   "where salesman_id = :salesmanId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0 ",
           nativeQuery = true
   )
   List<SalesmanTeam> findBySalesmanId(UUID salesmanId);

   @Query(
           value = "select * from salesman_team " +
                   "where sales_reference_id = :salesReferenceId ",
           nativeQuery = true
   )
   SalesmanTeam findBySalesReferenceId(String salesReferenceId);

   @Modifying
   @Query(
           value = "update salesman_team " +
                   "set deleted_by = :deletedBy, " +
                   "deleted_at = :deletedAt, " +
                   "operation_status = 0, " +
                   "visible_status = 0, " +
                   "enable_status = 0, " +
                   "deleted_status = 1 " +
                   "where salesman_team_id in (:salesmanTeamIds) " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Integer deleteBySalesmanTeamIds(List<UUID> salesmanTeamIds, UUID deletedBy, LocalDateTime deletedAt);
}
