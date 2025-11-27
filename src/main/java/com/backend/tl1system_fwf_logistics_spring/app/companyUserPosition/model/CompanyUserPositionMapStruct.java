package com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyUserPositionMapStruct {

     CompanyUserPosition companyUserPositionCreateDtoToCompanyUserPosition(CompanyUserPositionCreateDto companyUserPositionCreateDto);

     CompanyUserPosition companyUserPositionUpdateDtoToCompanyUserPosition(CompanyUserPositionUpdateDto companyUserPositionUpdateDto);

}
