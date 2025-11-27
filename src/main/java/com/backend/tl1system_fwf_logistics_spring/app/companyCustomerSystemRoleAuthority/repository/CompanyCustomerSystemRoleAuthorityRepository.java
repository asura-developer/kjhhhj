 package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRoleAuthority.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRoleAuthority.model.CompanyCustomerSystemRoleAuthority;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyCustomerSystemRoleAuthorityRepository extends CrudRepository<CompanyCustomerSystemRoleAuthority, UUID> {

 }
