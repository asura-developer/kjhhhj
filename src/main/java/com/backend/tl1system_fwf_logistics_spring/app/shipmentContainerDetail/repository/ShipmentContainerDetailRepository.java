package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetail;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ShipmentContainerDetailRepository extends CrudRepository<ShipmentContainerDetail, UUID> {

   @Query(
           value = "select * from shipment_container_detail " +
                   "where shipment_container_id = :shipmentContainerId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   List<ShipmentContainerDetail> findByShipmentContainerId(UUID shipmentContainerId);

   @Query(
           value = "select * from shipment_container_detail " +
                   "where shipment_container_detail_id = :shipmentContainerDetailId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   ShipmentContainerDetail findByShipmentContainerDetailId(UUID shipmentContainerDetailId);

   @Modifying
   @Query(
           value = "update shipment_container_detail " +
                   "set deleted_by = :deletedBy, " +
                   "deleted_at = :deletedAt, " +
                   "operation_status = 0, " +
                   "visible_status = 0, " +
                   "enable_status = 0, " +
                   "deleted_status = 1 " +
                   "where shipment_container_detail_id in (:shipmentItemIds) " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Integer deleteByShipmentContainerDetailIds(List<UUID> shipmentItemIds, UUID deletedBy, LocalDateTime deletedAt);
}
