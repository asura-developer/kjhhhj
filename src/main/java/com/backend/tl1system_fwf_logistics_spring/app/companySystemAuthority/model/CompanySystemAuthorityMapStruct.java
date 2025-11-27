package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatformMapStruct;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {CompanySystemAuthorityPlatformMapStruct.class})
public interface CompanySystemAuthorityMapStruct {
    CompanySystemAuthority companySystemAuthorityCreateDtoToCompanySystemAuthority(CompanySystemAuthorityCreateDto createDto);
    CompanySystemAuthority companySystemAuthorityUpdateDtoToCompanySystemAuthority(CompanySystemAuthorityUpdateDto updateDto);
}
