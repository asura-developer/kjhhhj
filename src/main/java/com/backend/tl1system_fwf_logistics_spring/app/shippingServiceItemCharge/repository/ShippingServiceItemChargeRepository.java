 package com.backend.tl1system_fwf_logistics_spring.app.shippingServiceItemCharge.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shippingServiceItemCharge.model.ShippingServiceItemCharge;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ShippingServiceItemChargeRepository extends CrudRepository<ShippingServiceItemCharge, UUID> {

 }
