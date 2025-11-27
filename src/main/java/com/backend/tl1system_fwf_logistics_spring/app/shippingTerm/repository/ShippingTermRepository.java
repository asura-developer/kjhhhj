 package com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.model.ShippingTerm;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ShippingTermRepository extends CrudRepository<ShippingTerm, UUID> {

 }
