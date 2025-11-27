package com.backend.tl1system_fwf_logistics_spring.app.systemSiteType.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SystemSiteTypeMapStruct {

     SystemSiteType systemSiteTypeCreateDtoToSystemSiteType(SystemSiteTypeCreateDto createDto);

     SystemSiteType systemSiteTypeUpdateDtoToSystemSiteType(SystemSiteTypeUpdateDto updateDto);

}
