 package com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model.CompanyBranchType;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.util.UUID;

 @Repository
 public interface CompanyBranchTypeRepository extends CrudRepository<CompanyBranchType, UUID> {

 }
