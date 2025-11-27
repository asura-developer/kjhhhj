 package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model.CompanyMobileRole;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyMobileRoleRepository extends CrudRepository<CompanyMobileRole, UUID> {

  @Query(
          value = "select * from company_mobile_role " +
                  "where company_mobile_role_id = :companyMobilRoleId " +
                  "and (enable_status = 1 and deleted_status = 0)",
          nativeQuery = true
  )
  CompanyMobileRole findByCompanyMobileRoleIdActive(UUID companyMobilRoleId);

  @Query(
          value = "select * from company_mobile_role " +
                  "where company_mobile_role_id = :companyMobileRoleId " +
                  "and deleted_status = 0",
          nativeQuery = true
  )
  CompanyMobileRole findByCompanyMobileRoleId(UUID companyMobileRoleId);


  @Query(
          value = "select * from company_mobile_role " +
                  "where company_mobile_role_code = :companyMobileRoleCode " +
                  "and company_mobile_role_id != :excludeCompanyMobileRoleId ",
          nativeQuery = true
  )
  CompanyMobileRole findByCompanyMobileRoleCode(String companyMobileRoleCode, UUID excludeCompanyMobileRoleId);

  @Query(
          value = "select * from company_mobile_role " +
                  "where company_mobile_role_code = :companyMobileRoleCode " +
                  "and deleted_status = 0",
          nativeQuery = true
  )
  CompanyMobileRole findByCompanyMobileRoleCode(String companyMobileRoleCode);

 }
