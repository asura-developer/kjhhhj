package com.backend.tl1system_fwf_logistics_spring.app.commodity.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommodityMapStruct {

     @Mapping(target = "commodityType.commodityTypeId", source = "commodityTypeId")
     Commodity commodityCreateDtoToCommodity(CommodityCreateDto commodityCreateDto);

     @Mapping(target = "commodityType.commodityTypeId", source = "commodityTypeId")
     Commodity commodityUpdateDtoToCommodity(CommodityUpdateDto commodityUpdateDto);

}
