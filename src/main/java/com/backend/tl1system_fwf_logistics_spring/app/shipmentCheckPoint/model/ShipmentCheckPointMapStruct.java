package com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShipmentCheckPointMapStruct {

     @Mapping(target = "shipment.shipmentId", source = "shipmentId")
     @Mapping(target = "site.siteId", source = "siteId")
     @Mapping(target = "checkPoint.checkPointId", source = "checkPointId")
     @Mapping(target = "checkPointBy.userAuthId", source = "checkPointBy")
     ShipmentCheckPoint shipmentCheckPointCreateDtoToShipmentCheckPoint(ShipmentCheckPointCreateDto createDto);

     ShipmentCheckPoint shipmentCheckPointUpdateDtoToShipmentCheckPoint(ShipmentCheckPointUpdateDto updateDto);

}
