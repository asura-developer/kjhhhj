 package com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.ShipmentRoute;
 import org.springframework.data.jpa.repository.Modifying;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.time.LocalDateTime;
 import java.util.List;
 import java.util.UUID;

@Repository
public interface ShipmentRouteRepository extends CrudRepository<ShipmentRoute, UUID> {

    @Query(
           value = "select * from shipment_route " +
                   "where shipment_route_id = :shipmentRouteId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
    )
    ShipmentRoute findByShipmentRouteId(UUID shipmentRouteId);

    @Modifying
    @Query(
            value = "update shipment_route " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where shipment_route_id in (:shipmentRouteIds) " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByShipmentRouteIds(List<UUID> shipmentRouteIds, UUID deletedBy, LocalDateTime deletedAt);

    @Query(
            value = "select * from shipment_route " +
                    "where hbl_number = :hblNumber " ,
            nativeQuery = true
    )
    ShipmentRoute findByHBLNumber(String hblNumber);

    @Query(
            value = "select * from shipment_route " +
                    "where hbl_number = :hblNumber " +
                    "and shipment_route_id != :excludeShipmentRouteId" ,
            nativeQuery = true
    )
    ShipmentRoute findByHBLNumber(String hblNumber, UUID excludeShipmentRouteId);
}
