package com.backend.tl1system_fwf_logistics_spring.app.shippingService.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShippingServiceMapStruct {

     ShippingService shippingServiceCreateDtoToShippingService(ShippingServiceCreateDto createDto);

     ShippingService shippingServiceUpdateDtoToShippingService(ShippingServiceUpdateDto updateDto);

}
