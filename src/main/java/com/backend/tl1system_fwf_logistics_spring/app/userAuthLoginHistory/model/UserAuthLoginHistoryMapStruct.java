package com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserAuthLoginHistoryMapStruct {

     UserAuthLoginHistory userAuthLoginHistoryCreateDtoToUserAuthLoginHistory(UserAuthLoginHistoryCreateDto createDto);

     UserAuthLoginHistory userAuthLoginHistoryUpdateDtoToUserAuthLoginHistory(UserAuthLoginHistoryUpdateDto updateDto);

}
