package com.backend.tl1system_fwf_logistics_spring.app.salesTeam.repository;

import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.model.SalesTeam;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface SalesTeamRepository extends CrudRepository<SalesTeam, UUID> {

    @Query(
            value = "select * from sales_team " +
                    "where sales_team_id = :salesTeamId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    SalesTeam findBySalesTeamId(UUID salesTeamId);

    @Query(
            value = "select * from sales_team " +
                    "where sales_team_code = :salesTeamCode ",
            nativeQuery = true
    )
    SalesTeam findBySalesTeamCode(String salesTeamCode);
}
