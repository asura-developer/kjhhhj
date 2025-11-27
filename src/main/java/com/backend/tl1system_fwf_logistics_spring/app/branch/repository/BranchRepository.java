package com.backend.tl1system_fwf_logistics_spring.app.branch.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BranchRepository extends CrudRepository<Branch, UUID>{
    @Query(
            value = "select * from branch " +
                    "where branch_id = :branchId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Branch findByBranchIdActive(UUID branchId);

    @Query(
            value = "select * from branch " +
                    "where branch_id = :branchId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Branch findByBranchId(UUID branchId);

    @Query(
            value = "select * from branch " +
                    "where branch_code = :branchCode",
            nativeQuery = true
    )
    Branch findByBranchCode(String branchCode);

    @Query(
            value = "select * from branch " +
                    "where branch_code = :branchCode " +
                    "and branch_id != :excludeBranchId",
            nativeQuery = true
    )
    Branch findByBranchCode(String branchCode, UUID excludeBranchId);

}
