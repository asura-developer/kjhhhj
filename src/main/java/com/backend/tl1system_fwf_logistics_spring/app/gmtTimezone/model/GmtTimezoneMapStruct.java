package com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GmtTimezoneMapStruct {

     GmtTimezone gmtTimezoneCreateDtoToGmtTimezone(GmtTimezoneCreateDto gmtTimezoneCreateDto);

     GmtTimezone gmtTimezoneUpdateDtoToGmtTimezone(GmtTimezoneUpdateDto gmtTimezoneUpdateDto);

}
