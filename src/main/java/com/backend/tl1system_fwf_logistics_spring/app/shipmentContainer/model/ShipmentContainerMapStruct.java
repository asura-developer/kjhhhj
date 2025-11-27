package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetailMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ShipmentContainerDetailMapStruct.class})
public interface ShipmentContainerMapStruct {

     ShipmentContainer shipmentContainerCreateDtoToShipmentContainer(ShipmentContainerCreateDto createDto);

     ShipmentContainer shipmentContainerUpdateDtoToShipmentContainer(ShipmentContainerUpdateDto updateDto);

     @Mapping(target = "containerSize.containerSizeId", source = "containerSizeId")
     ShipmentContainer shipmentContainerSaveDtoToShipmentContainer(ShipmentContainerSaveDto saveDto);

}
