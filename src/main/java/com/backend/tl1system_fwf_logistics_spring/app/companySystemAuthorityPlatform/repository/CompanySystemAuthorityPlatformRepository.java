package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatform;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@Repository
public interface CompanySystemAuthorityPlatformRepository extends CrudRepository<CompanySystemAuthorityPlatform, UUID>{
   @Query(
           value = "select * from company_system_authority_platform " +
                   "where company_system_authority_platform_id = :companySystemAuthorityPlatformId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   CompanySystemAuthorityPlatform findByCompanySystemAuthorityPlatformId(UUID companySystemAuthorityPlatformId);

   @Query(
           value = "select * from company_system_authority_platform " +
                   "where company_system_authority_id = :companySystemAuthorityId " +
                   "and authority_platform_code = :authorityPlatformCode " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   CompanySystemAuthorityPlatform findCompanySystemAuthorityExist(UUID companySystemAuthorityId, String authorityPlatformCode);

   @Modifying
   @Query(
           value = "update company_system_authority_platform " +
                   "set deleted_by = :deletedBy, " +
                   "deleted_at = :deletedAt, " +
                   "operation_status = 0, " +
                   "visible_status = 0, " +
                   "enable_status = 0, " +
                   "deleted_status = 1 " +
                   "where company_system_authority_platform_id in (:companySystemAuthorityPlatformId) " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Integer deleteByCompanySystemAuthorityPlatformIds(List<UUID> companySystemAuthorityPlatformId, UUID deletedBy, LocalDateTime deletedAt);
}
