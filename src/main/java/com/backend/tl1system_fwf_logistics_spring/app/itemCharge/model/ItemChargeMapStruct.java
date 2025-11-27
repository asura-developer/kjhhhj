package com.backend.tl1system_fwf_logistics_spring.app.itemCharge.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ItemChargeMapStruct {

     ItemCharge itemChargeCreateDtoToItemCharge(ItemChargeCreateDto createDto);

     ItemCharge itemChargeUpdateDtoToItemCharge(ItemChargeUpdateDto updateDto);

}
