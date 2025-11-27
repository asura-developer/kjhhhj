package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyMobileRoleAuthorityMapStruct {

     CompanyMobileRoleAuthority companyMobileRoleAuthorityCreateDtoToCompanyMobileRoleAuthority(CompanyMobileRoleAuthorityCreateDto companyMobileRoleAuthorityCreateDto);

     CompanyMobileRoleAuthority companyMobileRoleAuthorityUpdateDtoToCompanyMobileRoleAuthority(CompanyMobileRoleAuthorityUpdateDto companyMobileRoleAuthorityUpdateDto);

}
