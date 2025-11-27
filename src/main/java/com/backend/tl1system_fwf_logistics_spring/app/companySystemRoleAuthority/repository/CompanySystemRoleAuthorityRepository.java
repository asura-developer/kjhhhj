package com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model.CompanySystemRoleAuthority;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface CompanySystemRoleAuthorityRepository extends CrudRepository<CompanySystemRoleAuthority, UUID> {

    @Query(
            value = "select * from company_system_role_authority " +
                    "where company_system_role_authority_id = :companySystemRoleAuthorityId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanySystemRoleAuthority findByCompanySystemRoleAuthorityId(UUID companySystemRoleAuthorityId);

    @Query(
            value = "select * from company_system_role_authority " +
                    "where company_system_role_id = :companySystemRoleId " +
                    "and company_system_authority_id = :companySystemAuthorityId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1",
            nativeQuery = true
    )
    CompanySystemRoleAuthority findCompanySystemAuthorityExistInCompanySystemRole(UUID companySystemRoleId, UUID companySystemAuthorityId);

    @Modifying
    @Query(
            value = "update company_system_role_authority " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where company_system_role_authority_id in (:companySystemRoleAuthorityIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByCompanySystemRoleAuthorityIds(List<UUID> companySystemRoleAuthorityIds, UUID deletedBy, LocalDateTime deletedAt);

}
