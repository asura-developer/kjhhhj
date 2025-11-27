package com.backend.tl1system_fwf_logistics_spring.app.shippingServiceItemCharge.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShippingServiceItemChargeMapStruct {

     ShippingServiceItemCharge shippingServiceItemChargeCreateDtoToShippingServiceItemCharge(ShippingServiceItemChargeCreateDto createDto);

     ShippingServiceItemCharge shippingServiceItemChargeUpdateDtoToShippingServiceItemCharge(ShippingServiceItemChargeUpdateDto updateDto);

}
