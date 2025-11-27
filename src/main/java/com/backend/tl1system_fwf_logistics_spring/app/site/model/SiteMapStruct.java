package com.backend.tl1system_fwf_logistics_spring.app.site.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SiteMapStruct {

     @Mapping(target = "subCompany.subCompanyId", source = "subCompanyId")
     @Mapping(target = "branch.branchId", source = "branchId")
     @Mapping(target = "companySiteType.companySiteTypeId", source = "companySiteTypeId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     Site siteCreateDtoToSite(SiteCreateDto createDto);

     @Mapping(target = "subCompany.subCompanyId", source = "subCompanyId")
     @Mapping(target = "branch.branchId", source = "branchId")
     @Mapping(target = "companySiteType.companySiteTypeId", source = "companySiteTypeId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     Site siteUpdateDtoToSite(SiteUpdateDto updateDto);

}
