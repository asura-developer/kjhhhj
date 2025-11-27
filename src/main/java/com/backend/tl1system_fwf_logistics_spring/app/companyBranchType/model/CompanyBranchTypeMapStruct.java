package com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyBranchTypeMapStruct {

     CompanyBranchType companyBranchTypeCreateDtoToCompanyBranchType(CompanyBranchTypeCreateDto companyBranchTypeCreateDto);

     CompanyBranchType companyBranchTypeUpdateDtoToCompanyBranchType(CompanyBranchTypeUpdateDto companyBranchTypeUpdateDto);

}
