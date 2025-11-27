package com.backend.tl1system_fwf_logistics_spring.app.commodityType.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommodityTypeMapStruct {

     CommodityType commodityTypeCreateDtoToCommodityType(CommodityTypeCreateDto commodityTypeCreateDto);

     CommodityType commodityTypeUpdateDtoToCommodityType(CommodityTypeUpdateDto commodityTypeUpdateDto);

}
