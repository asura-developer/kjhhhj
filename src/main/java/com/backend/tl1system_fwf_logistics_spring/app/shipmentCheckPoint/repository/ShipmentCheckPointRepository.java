package com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.model.ShipmentCheckPoint;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShipmentCheckPointRepository extends CrudRepository<ShipmentCheckPoint, UUID> {
   @Query(
           value = "select * from shipment_check_point " +
                   "where shipment_check_point_id = :shipmentCheckPointId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   ShipmentCheckPoint findByShipmentCheckPointId(UUID shipmentCheckPointId);

   @Query(
           value = "select * from shipment_check_point " +
                   "where shipment_id = :shipmentId " +
                   "and check_point_id = :checkPointId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   List<ShipmentCheckPoint> findCheckPoint(UUID shipmentId, UUID checkPointId);
   @Query(
           value = "select * from shipment_check_point " +
                   "where shipment_id = :shipmentId " +
                   "and check_point_id in (:checkPointIds) " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   List<ShipmentCheckPoint> findCheckPoint(UUID shipmentId, List<UUID> checkPointIds);
}
