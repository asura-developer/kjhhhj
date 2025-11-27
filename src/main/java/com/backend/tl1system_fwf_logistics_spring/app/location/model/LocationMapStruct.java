package com.backend.tl1system_fwf_logistics_spring.app.location.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LocationMapStruct {

     Location locationCreateDtoToLocation(LocationCreateDto createDto);

     Location locationUpdateDtoToLocation(LocationUpdateDto updateDto);

}
