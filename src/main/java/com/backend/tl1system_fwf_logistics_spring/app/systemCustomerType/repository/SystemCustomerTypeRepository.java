 package com.backend.tl1system_fwf_logistics_spring.app.systemCustomerType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.systemCustomerType.model.SystemCustomerType;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface SystemCustomerTypeRepository extends CrudRepository<SystemCustomerType, UUID> {

 }
