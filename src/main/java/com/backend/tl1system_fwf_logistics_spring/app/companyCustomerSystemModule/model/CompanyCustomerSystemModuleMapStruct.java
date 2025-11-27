package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyCustomerSystemModuleMapStruct {

     CompanyCustomerSystemModule companyCustomerSystemModuleCreateDtoToCompanyCustomerSystemModule(CompanyCustomerSystemModuleCreateDto createDto);

     CompanyCustomerSystemModule companyCustomerSystemModuleUpdateDtoToCompanyCustomerSystemModule(CompanyCustomerSystemModuleUpdateDto updateDto);

}
