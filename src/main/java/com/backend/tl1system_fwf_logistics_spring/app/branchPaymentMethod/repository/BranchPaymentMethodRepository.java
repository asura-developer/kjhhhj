 package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.BranchPaymentMethod;
 import org.springframework.data.jpa.repository.Modifying;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.time.LocalDateTime;
 import java.util.List;
 import java.util.UUID;

 @Repository
 public interface BranchPaymentMethodRepository extends CrudRepository<BranchPaymentMethod, UUID> {

    @Query(
        value = "select * from branch_payment_method " +
                "where branch_payment_method_id = :branchPaymentMethodId " +
                "and enable_status = 1 " +
                "and deleted_status = 0",
        nativeQuery = true
    )
    BranchPaymentMethod findByBranchPaymentMethodId(UUID branchPaymentMethodId);

    @Query(
        value = "select * from branch_payment_method " +
                "where branch_id = :branchId " +
                "and company_payment_method_id = :companyPaymentMethodId " +
                "and enable_status = 1 " +
                "and deleted_status = 0 " +
                "limit 1 ",
        nativeQuery = true
    )
    BranchPaymentMethod findCompanyPaymentMethodExistInBranch(UUID branchId, UUID companyPaymentMethodId);

    @Modifying
    @Query(
        value = "update branch_payment_method " +
                "set deleted_by = :deletedBy, " +
                "deleted_at = :deletedAt, " +
                "operation_status = 0, " +
                "visible_status = 0, " +
                "enable_status = 0, " +
                "deleted_status = 1 " +
                "where branch_payment_method_id in (:branchPaymentMethodIds) " +
                "and enable_status = 1 " +
                "and deleted_status = 0",
        nativeQuery = true
    )
    Integer deleteByBranchPaymentMethodIds(List<UUID> branchPaymentMethodIds, UUID deletedBy, LocalDateTime deletedAt);
 }
