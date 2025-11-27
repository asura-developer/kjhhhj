 package com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.model.ChargeableOption;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ChargeableOptionRepository extends CrudRepository<ChargeableOption, UUID> {

 }
