package com.backend.tl1system_fwf_logistics_spring.app.salesGroup.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SalesGroupMapStruct {

     SalesGroup salesGroupCreateDtoToSalesGroup(SalesGroupCreateDto salesGroupCreateDto);

     SalesGroup salesGroupUpdateDtoToSalesGroup(SalesGroupUpdateDto salesGroupUpdateDto);

}
