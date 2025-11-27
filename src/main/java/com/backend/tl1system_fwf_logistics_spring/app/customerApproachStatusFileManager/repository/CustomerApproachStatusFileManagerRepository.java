package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.CustomerApproachStatusFileManager;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerApproachStatusFileManagerRepository extends CrudRepository<CustomerApproachStatusFileManager, UUID> {
    @Query(
            value = "select * from customer_approach_status_file_manager " +
                    "where customer_approach_status_file_manager_id = :customerApproachStatusFileManagerId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CustomerApproachStatusFileManager findByCustomerApproachStatusFileManagerId(UUID customerApproachStatusFileManagerId);

    @Modifying
    @Query(
            value = "update customer_approach_status_file_manager " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where customer_approach_status_file_manager_id in (:customerApproachStatusFileManagerIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByCustomerApproachStatusFileManagerIds(List<UUID> customerApproachStatusFileManagerIds, UUID deletedBy, LocalDateTime deletedAt);
}
