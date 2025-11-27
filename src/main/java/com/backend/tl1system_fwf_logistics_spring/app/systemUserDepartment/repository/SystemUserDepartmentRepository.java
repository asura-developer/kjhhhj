 package com.backend.tl1system_fwf_logistics_spring.app.systemUserDepartment.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.systemUserDepartment.model.SystemUserDepartment;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface SystemUserDepartmentRepository extends CrudRepository<SystemUserDepartment, UUID> {

 }
