package com.backend.tl1system_fwf_logistics_spring.app.approachStatus.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApproachStatusMapStruct {

     ApproachStatus approachStatusCreateDtoToApproachStatus(ApproachStatusCreateDto createDto);

     ApproachStatus approachStatusUpdateDtoToApproachStatus(ApproachStatusUpdateDto updateDto);

}
