package com.backend.tl1system_fwf_logistics_spring.app.companySiteType.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanySiteTypeMapStruct {

     CompanySiteType companySiteTypeCreateDtoToCompanySiteType(CompanySiteTypeCreateDto createDto);

     CompanySiteType companySiteTypeUpdateDtoToCompanySiteType(CompanySiteTypeUpdateDto updateDto);

}
