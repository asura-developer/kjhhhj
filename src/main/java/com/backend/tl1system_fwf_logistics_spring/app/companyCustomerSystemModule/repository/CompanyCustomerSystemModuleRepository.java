 package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.model.CompanyCustomerSystemModule;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyCustomerSystemModuleRepository extends CrudRepository<CompanyCustomerSystemModule, UUID> {

 }
