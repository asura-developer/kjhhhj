 package com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.model.CompanyUserDepartment;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyUserDepartmentRepository extends CrudRepository<CompanyUserDepartment, UUID> {

 }
