 package com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.model.ShippingServiceMethod;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.util.List;
 import java.util.UUID;

 @Repository
 public interface ShippingServiceMethodRepository extends CrudRepository<ShippingServiceMethod, UUID> {

  @Query(
          value = "select * from shipping_service_method " +
                  "where shipping_service_id = :shippingServiceId " +
                  "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                  "and enable_status = 1 " +
                  "and deleted_status = 0 ",
          nativeQuery = true
  )
  List<ShippingServiceMethod> findByShippingServiceId(UUID shippingServiceId);

 }
