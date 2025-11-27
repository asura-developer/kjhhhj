package com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LogUserRequestMapStruct {

     LogUserRequest logUserRequestCreateDtoToLogUserRequest(LogUserRequestCreateDto createDto);

     LogUserRequest logUserRequestUpdateDtoToLogUserRequest(LogUserRequestUpdateDto updateDto);

}
