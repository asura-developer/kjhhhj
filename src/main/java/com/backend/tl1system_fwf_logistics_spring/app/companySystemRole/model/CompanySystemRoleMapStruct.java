package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model.CompanySystemRoleAuthorityMapStruct;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {CompanySystemRoleAuthorityMapStruct.class})
public interface CompanySystemRoleMapStruct {

    CompanySystemRole companySystemRoleCreateDtoToCompanySystemRole(CompanySystemRoleCreateDto companySystemRoleCreateDto);
    CompanySystemRole companySystemRoleUpdateDtoToCompanySystemRole(CompanySystemRoleUpdateDto companySystemRoleUpdateDto);
}
