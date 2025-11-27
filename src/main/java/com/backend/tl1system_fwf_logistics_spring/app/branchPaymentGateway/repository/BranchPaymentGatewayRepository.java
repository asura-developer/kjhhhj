package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.BranchPaymentGateway;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface BranchPaymentGatewayRepository extends CrudRepository<BranchPaymentGateway, UUID> {

    @Query(
         value = "select * from branch_payment_gateway " +
                 "where branch_payment_gateway_id = :branchPaymentGatewayId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",
         nativeQuery = true
    )
    BranchPaymentGateway findByBranchPaymentGatewayId(UUID branchPaymentGatewayId);

    @Query(
         value = "select * from branch_payment_gateway " +
                 "where branch_id = :branchId " +
                 "and company_payment_gateway_id = :companyPaymentGatewayId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0 " +
                 "limit 1 ",
         nativeQuery = true
    )
    BranchPaymentGateway findCompanyPaymentGatewayExistInBranch(UUID branchId, UUID companyPaymentGatewayId);

    @Modifying
    @Query(
        value = "update branch_payment_gateway " +
                "set deleted_by = :deletedBy, " +
                "deleted_at = :deletedAt, " +
                "operation_status = 0, " +
                "visible_status = 0, " +
                "enable_status = 0, " +
                "deleted_status = 1 " +
                "where branch_payment_gateway_id in (:branchPaymentGatewayIds) " +
                "and enable_status = 1 " +
                "and deleted_status = 0",
        nativeQuery = true
    )
    Integer deleteByBranchPaymentGatewayIds(List<UUID> branchPaymentGatewayIds, UUID deletedBy, LocalDateTime deletedAt);
}
