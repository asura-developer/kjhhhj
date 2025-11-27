package com.backend.tl1system_fwf_logistics_spring.app.village.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VillageMapStruct {

     @Mapping(target = "commune.communeId", source = "communeId")
     Village villageCreateDtoToVillage(VillageCreateDto createDto);

     @Mapping(target = "commune.communeId", source = "communeId")
     Village villageUpdateDtoToVillage(VillageUpdateDto updateDto);

}
