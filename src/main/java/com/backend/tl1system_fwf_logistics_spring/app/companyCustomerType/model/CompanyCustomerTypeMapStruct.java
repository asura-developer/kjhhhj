package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyCustomerTypeMapStruct {

     CompanyCustomerType companyCustomerTypeCreateDtoToCompanyCustomerType(CompanyCustomerTypeCreateDto companyCustomerTypeCreateDto);

     CompanyCustomerType companyCustomerTypeUpdateDtoToCompanyCustomerType(CompanyCustomerTypeUpdateDto companyCustomerTypeUpdateDto);

}
