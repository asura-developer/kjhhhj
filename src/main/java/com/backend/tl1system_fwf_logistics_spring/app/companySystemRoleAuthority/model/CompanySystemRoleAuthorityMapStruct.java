package com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanySystemRoleAuthorityMapStruct {

    @Mapping(target = "companySystemAuthority.companySystemAuthorityId", source = "companySystemAuthorityId")
    CompanySystemRoleAuthority CompanySystemRoleAuthorityCreateDtoToCompanySystemRoleAuthority (CompanySystemRoleAuthoritySaveDto createDto);
}
