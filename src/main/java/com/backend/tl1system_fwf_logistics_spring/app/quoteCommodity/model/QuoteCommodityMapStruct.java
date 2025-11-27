package com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface QuoteCommodityMapStruct {

     QuoteCommodity quoteCommodityCreateDtoToQuoteCommodity(QuoteCommodityCreateDto createDto);

     QuoteCommodity quoteCommodityUpdateDtoToQuoteCommodity(QuoteCommodityUpdateDto updateDto);

     @Mapping(target = "quote.quoteId", source = "quoteId")
     @Mapping(target = "commodity.commodityId", source = "commodityId")
     QuoteCommodity quoteCommditySaveDtoToQuoteCommodity(QuoteCommoditySaveDto saveDto);

}
