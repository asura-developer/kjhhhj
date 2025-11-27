package com.backend.tl1system_fwf_logistics_spring.app.uom.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UomMapStruct {

     Uom uomCreateDtoToUom(UomCreateDto createDto);

     Uom uomUpdateDtoToUom(UomUpdateDto updateDto);

}
