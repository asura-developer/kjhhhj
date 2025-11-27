package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyMobileRoleSectionMapStruct {

     CompanyMobileRoleSection companyMobileRoleSectionCreateDtoToCompanyMobileRoleSection(CompanyMobileRoleSectionCreateDto companyMobileRoleSectionCreateDto);

     CompanyMobileRoleSection companyMobileRoleSectionUpdateDtoToCompanyMobileRoleSection(CompanyMobileRoleSectionUpdateDto companyMobileRoleSectionUpdateDto);

}
