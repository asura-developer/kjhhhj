package com.backend.tl1system_fwf_logistics_spring.app.salesman.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SalesmanMapStruct {

     @Mapping(target = "salesmanType.salesmanTypeId", source = "salesmanTypeId")
     @Mapping(target = "userAuth.userAuthId", source = "userAuthId")
     Salesman salesmanCreateDtoToSalesman(SalesmanCreateDto salesmanCreateDto);

     @Mapping(target = "salesmanType.salesmanTypeId", source = "salesmanTypeId")
     @Mapping(target = "userAuth.userAuthId", source = "userAuthId")
     Salesman salesmanUpdateDtoToSalesman(SalesmanUpdateDto salesmanUpdateDto);

}
