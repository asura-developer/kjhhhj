package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerTypeTitle.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyCustomerTypeTitleMapStruct {

     CompanyCustomerTypeTitle companyCustomerTypeTitleCreateDtoToCompanyCustomerTypeTitle(CompanyCustomerTypeTitleCreateDto companyCustomerTypeTitleCreateDto);

     CompanyCustomerTypeTitle companyCustomerTypeTitleUpdateDtoToCompanyCustomerTypeTitle(CompanyCustomerTypeTitleUpdateDto companyCustomerTypeTitleUpdateDto);

}
