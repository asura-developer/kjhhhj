package com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShippingTermStatusMapStruct {

     ShippingTermStatus shippingTermStatusCreateDtoToShippingTermStatus(ShippingTermStatusCreateDto createDto);

     ShippingTermStatus shippingTermStatusUpdateDtoToShippingTermStatus(ShippingTermStatusUpdateDto updateDto);

}
