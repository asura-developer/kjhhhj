package com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShippingTermMapStruct {

     ShippingTerm shippingTermCreateDtoToShippingTerm(ShippingTermCreateDto createDto);

     ShippingTerm shippingTermUpdateDtoToShippingTerm(ShippingTermUpdateDto updateDto);

}
