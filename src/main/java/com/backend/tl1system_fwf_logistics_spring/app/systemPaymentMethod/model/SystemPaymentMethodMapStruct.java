package com.backend.tl1system_fwf_logistics_spring.app.systemPaymentMethod.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SystemPaymentMethodMapStruct {

     SystemPaymentMethod systemPaymentMethodCreateDtoToSystemPaymentMethod(SystemPaymentMethodCreateDto systemPaymentMethodCreateDto);

     SystemPaymentMethod systemPaymentMethodUpdateDtoToSystemPaymentMethod(SystemPaymentMethodUpdateDto systemPaymentMethodUpdateDto);

}
