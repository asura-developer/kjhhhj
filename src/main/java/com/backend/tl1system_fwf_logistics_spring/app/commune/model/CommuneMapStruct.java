package com.backend.tl1system_fwf_logistics_spring.app.commune.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommuneMapStruct {

     @Mapping(target = "district.districtId", source = "districtId")
     Commune communeCreateDtoToCommune(CommuneCreateDto communeCreateDto);

     @Mapping(target = "district.districtId", source = "districtId")
     Commune communeUpdateDtoToCommune(CommuneUpdateDto communeUpdateDto);

}
