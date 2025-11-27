package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrency;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface BranchCurrencyRepository extends CrudRepository<BranchCurrency, UUID> {

    @Query(
            value = "select * from branch_currency " +
                    "where branch_currency_id = :branchCurrencyId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    BranchCurrency findByBranchCurrencyId(UUID branchCurrencyId);

    @Query(
            value = "select * from branch_currency " +
                    "where branch_id = :branchId " +
                    "and currency_id = :currencyId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1 ",
            nativeQuery = true
    )
    BranchCurrency findCurrencyExistInBranch(UUID branchId, UUID currencyId);

    @Modifying
    @Query(
            value = "update branch_currency " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where branch_currency_id in (:branchCurrencyIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByBranchCurrencyIds(List<UUID> branchCurrencyIds, UUID deletedBy, LocalDateTime deletedAt);
}
