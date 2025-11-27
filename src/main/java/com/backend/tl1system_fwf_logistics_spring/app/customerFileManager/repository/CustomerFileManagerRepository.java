package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddress;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManager;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerFileManagerRepository extends CrudRepository<CustomerFileManager, UUID> {
    @Modifying
    @Query(
            value = "update customer_file_manager " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where customer_file_manager_id in (:customerFileManagerIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByCustomerFileManagerIds(List<UUID> customerFileManagerIds, UUID deletedBy, LocalDateTime deletedAt);

    @Query(
            value = "select * from customer_file_manager " +
                    "where customer_file_manager_id = :customerFileManagerId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CustomerFileManager findByCustomerFileManagerId(UUID customerFileManagerId);
}
