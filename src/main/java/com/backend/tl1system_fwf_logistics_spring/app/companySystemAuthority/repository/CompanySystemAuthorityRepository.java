package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.UUID;

public interface CompanySystemAuthorityRepository extends CrudRepository<CompanySystemAuthority, UUID> {
    Optional<CompanySystemAuthority> findCompanySystemAuthorityByCompanySystemAuthorityId(UUID companySystemAuthorityId);

    @Query(
            value = "select * from company_system_authority " +
                    "where company_system_authority_id = :companySystemAuthorityId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanySystemAuthority findByCompanySystemAuthorityIdActive(UUID companySystemAuthorityId);

    @Query(
            value = "select * from company_system_authority " +
                    "where company_system_authority_id = :companySystemAuthorityId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanySystemAuthority findByCompanySystemAuthorityId(UUID companySystemAuthorityId);
}
