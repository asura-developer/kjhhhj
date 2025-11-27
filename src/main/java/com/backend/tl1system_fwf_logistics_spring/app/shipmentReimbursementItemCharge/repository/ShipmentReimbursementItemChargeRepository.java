 package com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model.ShipmentReimbursementItemCharge;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ShipmentReimbursementItemChargeRepository extends CrudRepository<ShipmentReimbursementItemCharge, UUID> {

 }
