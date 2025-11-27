package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthoritySaveDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyMobileRoleMapStruct {

     CompanyMobileRole companyMobileRoleCreateDtoToCompanyMobileRole(CompanyMobileRoleCreateDto companyMobileRoleCreateDto);

     CompanyMobileRole companyMobileRoleUpdateDtoToCompanyMobileRole(CompanyMobileRoleUpdateDto companyMobileRoleUpdateDto);

     @Mapping(source = "companyMobileRoleSectionId", target = "companyMobileRoleSection.companyMobileRoleSectionId")
     @Mapping(source = "companySystemAuthorityId", target = "companySystemAuthority.companySystemAuthorityId")
     CompanyMobileRoleAuthority companyMobileRoleAuthoritySaveDtoToCompanyMobileRoleAuthority(CompanyMobileRoleAuthoritySaveDto companyMobileRoleAuthoritySaveDto);
}

