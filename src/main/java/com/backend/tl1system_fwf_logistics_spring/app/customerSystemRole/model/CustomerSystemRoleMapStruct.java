package com.backend.tl1system_fwf_logistics_spring.app.customerSystemRole.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerSystemRoleMapStruct {

     CustomerSystemRole customerSystemRoleCreateDtoToCustomerSystemRole(CustomerSystemRoleCreateDto createDto);

     CustomerSystemRole customerSystemRoleUpdateDtoToCustomerSystemRole(CustomerSystemRoleUpdateDto updateDto);

}
