 package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthority;
 import org.springframework.data.jpa.repository.Modifying;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.time.LocalDateTime;
 import java.util.List;
 import java.util.UUID;

 @Repository
 public interface CompanyMobileRoleAuthorityRepository extends CrudRepository<CompanyMobileRoleAuthority, UUID> {

  @Query(
          value = "select * from company_mobile_role_authority " +
                  "where company_mobile_role_authority_id = :companyMobileRoleAuthorityId " +
                  "and (enable_status = 1 and deleted_status = 0)",
          nativeQuery = true
  )
  CompanyMobileRoleAuthority findByCompanyMobileRoleAuthorityId(UUID companyMobileRoleAuthorityId);

  @Modifying
  @Query(
          value = "update company_mobile_role_authority " +
                  "set deleted_by = :deletedBy, " +
                  "deleted_at = :deletedAt, " +
                  "operation_status = 0, " +
                  "visible_status = 0, " +
                  "enable_status = 0, " +
                  "deleted_status = 1 " +
                  "where company_mobile_role_authority_id in (:companyMobileRoleAuthorityIds) " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0",
          nativeQuery = true
  )
  Integer deleteByCompanyMobileRoleAuthorityIds(List<UUID> companyMobileRoleAuthorityIds, UUID deletedBy, LocalDateTime deletedAt);

  @Modifying
  @Query(
          value = "update company_mobile_role_authority " +
                  "set deleted_by = :deletedBy, " +
                  "deleted_at = :deletedAt, " +
                  "operation_status = 0, " +
                  "visible_status = 0, " +
                  "enable_status = 0, " +
                  "deleted_status = 1 " +
                  "where company_mobile_role_section_id in (:companyMobileRoleSectionIds) " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0",
          nativeQuery = true
  )
  Integer deleteByCompanyMobileRoleSectionIds(List<UUID> companyMobileRoleSectionIds, UUID deletedBy, LocalDateTime deletedAt);

  @Query(
          value = "select * from company_mobile_role_authority " +
                  "where company_mobile_role_section_id = :companyMobileRoleSectionId " +
                  "and company_system_authority_id = :companySystemAuthorityId " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0 " +
                  "limit 1",
          nativeQuery = true
  )
  CompanyMobileRoleAuthority findCompanySystemAuthorityExistInCompanyMobileRoleSection(UUID companyMobileRoleSectionId, UUID companySystemAuthorityId);
 }
