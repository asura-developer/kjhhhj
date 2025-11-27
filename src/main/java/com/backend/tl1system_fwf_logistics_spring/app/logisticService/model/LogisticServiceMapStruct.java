package com.backend.tl1system_fwf_logistics_spring.app.logisticService.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LogisticServiceMapStruct {

     LogisticService logisticServiceCreateDtoToLogisticService(LogisticServiceCreateDto createDto);

     LogisticService logisticServiceUpdateDtoToLogisticService(LogisticServiceUpdateDto updateDto);

}
