package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRole.repository;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRole.model.CompanyCustomerSystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CompanyCustomerSystemRoleRepository extends CrudRepository<CompanyCustomerSystemRole, UUID> {

    @Query(
            value = "select * from company_customer_system_role " +
                    "where company_customer_system_role_id = :companyCustomerSystemRoleId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "and (uau.active_at <= now() and (uau.expire_at > now() or uau.expire_at is null))",
            nativeQuery = true
    )
    CompanyCustomerSystemRole findByCompanyCustomerSystemRoleIdActive(UUID companyCustomerSystemRoleId);

 @Query(
         value = "select * from company_customer_system_role " +
                 "where company_customer_system_role_code = :companyCustomerSystemRoleCode " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0 " +
                 "and (active_at <= now() and (expire_at > now() or expire_at is null)) ",
         nativeQuery = true
 )
 CompanyCustomerSystemRole findByCompanyCustomerSystemRoleCodeActive(String companyCustomerSystemRoleCode);
}
