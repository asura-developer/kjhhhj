 package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerTypeTitle.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerTypeTitle.model.CompanyCustomerTypeTitle;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyCustomerTypeTitleRepository extends CrudRepository<CompanyCustomerTypeTitle, UUID> {

 }
