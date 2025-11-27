 package com.backend.tl1system_fwf_logistics_spring.app.shippingType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shippingType.model.ShippingType;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.util.UUID;

 @Repository
 public interface ShippingTypeRepository extends CrudRepository<ShippingType, UUID> {

  @Query(
          value = "select * from shipping_type " +
                  "where shipping_type_id = :shippingTypeId " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0 " +
                  "and (active_at <= now() and (expire_at > now() or expire_at is null))" ,
          nativeQuery = true
  )
  ShippingType findByShippingTypeIdActive(UUID shippingTypeId);

 }
