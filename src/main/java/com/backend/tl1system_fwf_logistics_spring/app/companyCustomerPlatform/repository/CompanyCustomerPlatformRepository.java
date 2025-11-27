 package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.model.CompanyCustomerPlatform;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyCustomerPlatformRepository extends CrudRepository<CompanyCustomerPlatform, UUID> {

 }
