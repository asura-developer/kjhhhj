package com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.model.CustomerSystemRole;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerSystemRoleRepository extends CrudRepository<CustomerSystemRole, UUID> {

    @Query(
            value = "select * from customer_system_role " +
                    "where customer_system_role_id = :customerSystemRoleId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CustomerSystemRole findByCustomerSystemRoleId(UUID customerSystemRoleId);

    @Query(
            value = "select * from customer_system_role " +
                    "where customer_id = :customerId " +
                    "and company_customer_system_role_id = :companyCustomerSystemRoleId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1 ",
            nativeQuery = true
    )
    CustomerSystemRole findCompanyCustomerSystemRoleExistInCustomer(UUID customerId, UUID companyCustomerSystemRoleId);

    @Modifying
    @Query(
            value = "update customer_system_role " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where customer_system_role_id in (:customerSystemRoleIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByCustomerSystemRoleIds(List<UUID> customerSystemRoleIds, UUID deletedBy, LocalDateTime deletedAt);
}
