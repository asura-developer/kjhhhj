package com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model.ShipmentItemCharge;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ShipmentItemChargeRepository extends CrudRepository<ShipmentItemCharge, UUID> {

}
