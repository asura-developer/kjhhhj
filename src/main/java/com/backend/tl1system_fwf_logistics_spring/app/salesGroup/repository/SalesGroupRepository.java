package com.backend.tl1system_fwf_logistics_spring.app.salesGroup.repository;

import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.model.SalesGroup;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface SalesGroupRepository extends CrudRepository<SalesGroup, UUID> {
    @Query(
            value = "select * from sales_group " +
                    "where sales_group_id = :salesGroupId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    SalesGroup findBySalesGroupId(UUID salesGroupId);

    @Query(
            value = "select * from sales_group " +
                    "where sales_group_code = :salesGroupCode " ,
            nativeQuery = true
    )
    SalesGroup findBySalesGroupCode(String salesGroupCode);
}