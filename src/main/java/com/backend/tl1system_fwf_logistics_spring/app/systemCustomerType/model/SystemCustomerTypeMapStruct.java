package com.backend.tl1system_fwf_logistics_spring.app.systemCustomerType.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SystemCustomerTypeMapStruct {

     SystemCustomerType systemCustomerTypeCreateDtoToSystemCustomerType(SystemCustomerTypeCreateDto systemCustomerTypeCreateDto);

     SystemCustomerType systemCustomerTypeUpdateDtoToSystemCustomerType(SystemCustomerTypeUpdateDto systemCustomerTypeUpdateDto);

}
