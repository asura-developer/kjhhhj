package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model.CompanyCustomerSystemAuthority;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CompanyCustomerSystemAuthorityRepository extends CrudRepository<CompanyCustomerSystemAuthority, UUID> {

    @Query(
            value = "select * from company_customer_system_authority " +
                    "where company_customer_system_authority_id = :companyCustomerSystemAuthorityId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanyCustomerSystemAuthority findByCompanyCustomerSystemAuthorityIdActive(UUID companyCustomerSystemAuthorityId);

    @Query(
            value = "select * from company_customer_system_authority " +
                    "where company_customer_system_authority_id = :companyCustomerSystemAuthorityId " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CompanyCustomerSystemAuthority findByCompanyCustomerSystemAuthorityId(UUID companyCustomerSystemAuthorityId);
}
