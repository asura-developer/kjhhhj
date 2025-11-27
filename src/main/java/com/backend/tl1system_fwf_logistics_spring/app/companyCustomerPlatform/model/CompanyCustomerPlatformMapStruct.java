package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyCustomerPlatformMapStruct {

     CompanyCustomerPlatform companyCustomerPlatformCreateDtoToCompanyCustomerPlatform(CompanyCustomerPlatformCreateDto companyCustomerPlatformCreateDto);

     CompanyCustomerPlatform companyCustomerPlatformUpdateDtoToCompanyCustomerPlatform(CompanyCustomerPlatformUpdateDto companyCustomerPlatformUpdateDto);

}
