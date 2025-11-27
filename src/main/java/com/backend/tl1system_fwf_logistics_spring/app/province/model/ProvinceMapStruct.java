package com.backend.tl1system_fwf_logistics_spring.app.province.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProvinceMapStruct {

     @Mapping(target = "country.countryId", source = "countryId")
     Province provinceCreateDtoToProvince(ProvinceCreateDto provinceCreateDto);

     @Mapping(target = "country.countryId", source = "countryId")
     Province provinceUpdateDtoToProvince(ProvinceUpdateDto provinceUpdateDto);

}
