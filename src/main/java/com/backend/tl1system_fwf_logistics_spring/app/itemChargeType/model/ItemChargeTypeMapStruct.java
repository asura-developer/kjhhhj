package com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ItemChargeTypeMapStruct {

     ItemChargeType itemChargeTypeCreateDtoToItemChargeType(ItemChargeTypeCreateDto createDto);

     ItemChargeType itemChargeTypeUpdateDtoToItemChargeType(ItemChargeTypeUpdateDto updateDto);

}
