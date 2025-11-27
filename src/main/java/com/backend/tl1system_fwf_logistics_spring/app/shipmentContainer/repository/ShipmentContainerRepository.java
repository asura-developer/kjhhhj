package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainer;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ShipmentContainerRepository extends CrudRepository<ShipmentContainer, UUID> {

    @Query(
            value = "select * from shipment_container " +
                    "where shipment_id = :shipmentId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    List<ShipmentContainer> findByShipmentId(UUID shipmentId);

    @Query(
            value = "select * from shipment_container " +
                    "where shipment_container_id = :shipmentContainerId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    ShipmentContainer findByShipmentContainerId(UUID shipmentContainerId);

    @Query(
            value = "select * from shipment_container " +
                    "where container_number = :containerNumber " ,
            nativeQuery = true
    )
    ShipmentContainer findByContainerNumber(String containerNumber);

    @Query(
            value = "select * from shipment_container " +
                    "where container_number = :containerNumber " +
                    "and shipment_container_id != :excludeShipmentContainerId" ,
            nativeQuery = true
    )
    ShipmentContainer findByContainerNumber(String containerNumber, UUID excludeShipmentContainerId);



    @Query(
            value = "select * from shipment_container " +
                    "where container_seal_number = :containerSealNumber " ,
            nativeQuery = true
    )
    ShipmentContainer findByContainerSealNumber(String containerSealNumber);

    @Query(
            value = "select * from shipment_container " +
                    "where container_seal_number = :containerSealNumber " +
                    "and shipment_container_id != :excludeShipmentContainerId" ,
            nativeQuery = true
    )
    ShipmentContainer findByContainerSealNumber(String containerSealNumber, UUID excludeShipmentContainerId);

    @Modifying
    @Query(
            value = "update shipment_container " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where shipment_container_id in (:shipmentContainerIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByShipmentContainerIds(List<UUID> shipmentContainerIds, UUID deletedBy, LocalDateTime deletedAt);

}
