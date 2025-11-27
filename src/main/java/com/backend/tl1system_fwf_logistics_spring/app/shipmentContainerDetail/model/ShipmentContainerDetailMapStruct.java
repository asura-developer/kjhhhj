package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShipmentContainerDetailMapStruct {

     ShipmentContainerDetail shipmentCreateDtoToShipment(ShipmentContainerDetailCreateDto createDto);

     ShipmentContainerDetail shipmentUpdateDtoToShipment(ShipmentContainerDetailUpdateDto updateDto);

     @Mapping(target = "commodity.commodityId", source = "commodityId")
     ShipmentContainerDetail shipmentSaveDtoToShipment(ShipmentContainerDetailSaveDto saveDto);

}
