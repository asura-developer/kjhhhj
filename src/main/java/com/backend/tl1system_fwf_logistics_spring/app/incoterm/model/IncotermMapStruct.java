package com.backend.tl1system_fwf_logistics_spring.app.incoterm.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IncotermMapStruct {

     Incoterm incotermCreateDtoToIncoterm(IncotermCreateDto createDto);

     Incoterm incotermUpdateDtoToIncoterm(IncotermUpdateDto updateDto);

}
