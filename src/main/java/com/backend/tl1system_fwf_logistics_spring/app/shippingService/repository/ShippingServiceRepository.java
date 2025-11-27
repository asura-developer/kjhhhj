package com.backend.tl1system_fwf_logistics_spring.app.shippingService.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shippingService.model.ShippingService;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ShippingServiceRepository extends CrudRepository<ShippingService, UUID> {

    @Query(
           value = "select * from shipping_service " +
                   "where shipping_service_id = :shippingServiceId " +
                   "and deleted_status = 0",
           nativeQuery = true
    )
    ShippingService findByShippingServiceId(UUID shippingServiceId);

    @Query(
         value = "select * from shipping_service " +
                 "where shipping_service_id = :shippingServiceId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0 " +
                 "and (active_at <= now() and (expire_at > now() or expire_at is null))" ,
         nativeQuery = true
    )
    ShippingService findByShippingServiceIdActive(UUID shippingServiceId);


}
