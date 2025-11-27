package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface CompanySystemRoleRepository extends CrudRepository<CompanySystemRole, UUID> {
    @Query(
            value = "select * from company_system_role " +
                    "where company_system_role_id = :companySystemRoleId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanySystemRole findByCompanySystemRoleIdActive(UUID companySystemRoleId);

    @Query(
            value = "select * from company_system_role " +
                    "where company_system_role_id = :companySystemRoleId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanySystemRole findByCompanySystemRoleId(UUID companySystemRoleId);

    @Query(
            value = "select * from company_system_role " +
                    "where company_system_role_code = :companySystemRoleCode " +
                    "and company_system_role_id != :excludeCompanySystemRoleId",
            nativeQuery = true
    )
    CompanySystemRole findByCompanySystemRoleCode(String companySystemRoleCode, UUID excludeCompanySystemRoleId);

    @Query(
            value = "select * from company_system_role " +
                    "where company_system_role_code = :companySystemRoleCode",
            nativeQuery = true
    )
    CompanySystemRole findByCompanySystemRoleCode(String companySystemRoleCode);
}
