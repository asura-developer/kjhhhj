package com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyPaymentMethodMapStruct {

     CompanyPaymentMethod companyPaymentMethodCreateDtoToCompanyPaymentMethod(CompanyPaymentMethodCreateDto companyPaymentMethodCreateDto);

     CompanyPaymentMethod companyPaymentMethodUpdateDtoToCompanyPaymentMethod(CompanyPaymentMethodUpdateDto companyPaymentMethodUpdateDto);

}
