package com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyUserDepartmentMapStruct {

     CompanyUserDepartment companyUserDepartmentCreateDtoToCompanyUserDepartment(CompanyUserDepartmentCreateDto companyUserDepartmentCreateDto);

     CompanyUserDepartment companyUserDepartmentUpdateDtoToCompanyUserDepartment(CompanyUserDepartmentUpdateDto companyUserDepartmentUpdateDto);

}
