package com.backend.tl1system_fwf_logistics_spring.app.shippingType.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShippingTypeMapStruct {

     ShippingType shippingTypeCreateDtoToShippingType(ShippingTypeCreateDto createDto);

     ShippingType shippingTypeUpdateDtoToShippingType(ShippingTypeUpdateDto updateDto);

}
