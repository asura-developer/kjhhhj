 package com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.model.ItemChargeType;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ItemChargeTypeRepository extends CrudRepository<ItemChargeType, UUID> {

 }
