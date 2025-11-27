package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model.CustomerApproachStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CustomerApproachStatusRepository extends CrudRepository<CustomerApproachStatus, UUID> {

    @Query(
            value = "select * from customer_approach_status " +
                    "where customer_approach_status_id = :customerApproachStatusId " +
                    "and deleted_status = 0 ",
            nativeQuery = true
    )
    CustomerApproachStatus findByCustomerApproachStatusId(UUID customerApproachStatusId);

    @Query(
            value = "select * from customer_approach_status " +
                    "where approach_status_id = :approachStatusId " +
                    "and customer_id = :customerId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    CustomerApproachStatus checkOperationExist(UUID customerId, UUID approachStatusId);
}
