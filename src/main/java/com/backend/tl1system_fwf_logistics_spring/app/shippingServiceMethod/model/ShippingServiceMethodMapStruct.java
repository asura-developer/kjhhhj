package com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShippingServiceMethodMapStruct {

     ShippingServiceMethod shippingServiceMethodCreateDtoToShippingServiceMethod(ShippingServiceMethodCreateDto createDto);

     ShippingServiceMethod shippingServiceMethodUpdateDtoToShippingServiceMethod(ShippingServiceMethodUpdateDto updateDto);

}
