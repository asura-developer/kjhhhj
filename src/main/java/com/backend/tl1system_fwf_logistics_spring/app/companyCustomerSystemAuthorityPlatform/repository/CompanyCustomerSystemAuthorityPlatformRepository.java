package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.CompanyCustomerSystemAuthorityPlatform;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CompanyCustomerSystemAuthorityPlatformRepository extends CrudRepository<CompanyCustomerSystemAuthorityPlatform, UUID> {

    @Query(
            value = "select * from company_customer_system_authority_platform " +
                    "where company_customer_system_authority_platform_id = :companyCustomerSystemAuthorityPlatformId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanyCustomerSystemAuthorityPlatform findByCompanyCustomerSystemAuthorityPlatformId(UUID companyCustomerSystemAuthorityPlatformId);

    @Query(
            value = "select * from company_customer_system_authority_platform " +
                    "where company_customer_system_authority_id = :companyCustomerSystemAuthorityId " +
                    "and authority_platform_code = :authorityPlatformCode " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanyCustomerSystemAuthorityPlatform findCompanyCustomerSystemAuthorityExist(UUID companyCustomerSystemAuthorityId, String authorityPlatformCode);

    @Modifying
    @Query(
            value = "update company_customer_system_authority_platform " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where company_customer_system_authority_platform_id in (:companyCustomerSystemAuthorityPlatformId)" +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByCompanyCustomerSystemAuthorityPlatformIds(List<UUID> companyCustomerSystemAuthorityPlatformId, UUID deletedBy, LocalDateTime deletedAt);
}
