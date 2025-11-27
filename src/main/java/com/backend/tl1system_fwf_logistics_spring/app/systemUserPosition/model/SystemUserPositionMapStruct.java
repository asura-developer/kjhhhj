package com.backend.tl1system_fwf_logistics_spring.app.systemUserPosition.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SystemUserPositionMapStruct {

     SystemUserPosition systemUserPositionCreateDtoToSystemUserPosition(SystemUserPositionCreateDto systemUserPositionCreateDto);

     SystemUserPosition systemUserPositionUpdateDtoToSystemUserPosition(SystemUserPositionUpdateDto systemUserPositionUpdateDto);

}
