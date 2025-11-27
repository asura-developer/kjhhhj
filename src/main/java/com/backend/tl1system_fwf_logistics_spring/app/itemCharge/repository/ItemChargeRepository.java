 package com.backend.tl1system_fwf_logistics_spring.app.itemCharge.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.itemCharge.model.ItemCharge;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ItemChargeRepository extends CrudRepository<ItemCharge, UUID> {

 }
