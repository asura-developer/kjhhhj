package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRole.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyCustomerSystemRoleMapStruct {

     CompanyCustomerSystemRole companyCustomerSystemRoleCreateDtoToCompanyCustomerSystemRole(CompanyCustomerSystemRoleCreateDto createDto);

     CompanyCustomerSystemRole companyCustomerSystemRoleUpdateDtoToCompanyCustomerSystemRole(CompanyCustomerSystemRoleUpdateDto updateDto);

}
