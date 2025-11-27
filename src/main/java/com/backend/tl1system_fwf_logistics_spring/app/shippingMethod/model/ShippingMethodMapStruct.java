package com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShippingMethodMapStruct {

     ShippingMethod shippingMethodCreateDtoToShippingMethod(ShippingMethodCreateDto createDto);

     ShippingMethod shippingMethodUpdateDtoToShippingMethod(ShippingMethodUpdateDto updateDto);

}
