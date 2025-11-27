package com.backend.tl1system_fwf_logistics_spring.app.district.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DistrictMapStruct {

     @Mapping(target = "province.provinceId", source = "provinceId")
     District districtCreateDtoToDistrict(DistrictCreateDto districtCreateDto);

     @Mapping(target = "province.provinceId", source = "provinceId")
     District districtUpdateDtoToDistrict(DistrictUpdateDto districtUpdateDto);

}
