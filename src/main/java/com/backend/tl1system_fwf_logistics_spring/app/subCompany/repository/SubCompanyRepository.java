 package com.backend.tl1system_fwf_logistics_spring.app.subCompany.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.util.UUID;

 @Repository
 public interface SubCompanyRepository extends CrudRepository<SubCompany, UUID> {
  SubCompany findSubCompanyBySubCompanyId(UUID subCompanyId);
 }
