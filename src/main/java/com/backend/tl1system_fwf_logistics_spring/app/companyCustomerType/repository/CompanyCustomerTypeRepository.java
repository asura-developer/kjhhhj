 package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.model.CompanyCustomerType;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyCustomerTypeRepository extends CrudRepository<CompanyCustomerType, UUID> {

 }
