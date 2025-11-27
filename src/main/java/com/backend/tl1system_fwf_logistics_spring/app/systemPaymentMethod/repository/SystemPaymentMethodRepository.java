 package com.backend.tl1system_fwf_logistics_spring.app.systemPaymentMethod.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.systemPaymentMethod.model.SystemPaymentMethod;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface SystemPaymentMethodRepository extends CrudRepository<SystemPaymentMethod, UUID> {

 }
