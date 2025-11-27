 package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSection;
 import org.springframework.data.jpa.repository.Modifying;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.time.LocalDateTime;
 import java.util.List;
 import java.util.UUID;

 @Repository
 public interface CompanyMobileRoleSectionRepository extends CrudRepository<CompanyMobileRoleSection, UUID> {

  @Query(
          value = "select * from company_mobile_role_section " +
                  "where company_mobile_role_section_id = :companyMobileRoleSectionId " +
                  "and (enable_status = 1 and deleted_status = 0)",
          nativeQuery = true
  )
  CompanyMobileRoleSection findByCompanyMobileRoleSectionId(UUID companyMobileRoleSectionId);

  @Query(
          value = "select * from company_mobile_role_section " +
                  "where company_mobile_role_section_code = :companyMobileRoleSectionCode ",
          nativeQuery = true
  )
  CompanyMobileRoleSection findByCompanyMobileRoleSectionCode(String companyMobileRoleSectionCode);

  @Query(
          value = "select * from company_mobile_role_section " +
                  "where company_mobile_role_section_code = :companyMobileRoleSectionCode " +
                  "and company_mobile_role_section_id != :excludeCompanyMobileRoleSectionId ",
          nativeQuery = true
  )
  CompanyMobileRoleSection findByCompanyMobileRoleSectionCode(String companyMobileRoleSectionCode, UUID excludeCompanyMobileRoleSectionId);


  @Query(
          value = "select * from company_mobile_role_section " +
                  "where company_mobile_role_id = :companyMobileRoleId " +
                  "and company_mobile_role_section_code = :companyMobileRoleSectionCode " +
                  "and (enable_status = 1 and deleted_status = 0)",
          nativeQuery = true
  )
  CompanyMobileRoleSection findCompanyMobileRoleSectionExistInCompanyMobileRole(UUID companyMobileRoleId, String companyMobileRoleSectionCode);


  @Modifying
  @Query(
          value = "update company_mobile_role_section " +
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
 }
