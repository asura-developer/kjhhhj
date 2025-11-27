package com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SalesmanTeamMapStruct {

     SalesmanTeam salesmanTeamCreateDtoToSalesmanTeam(SalesmanTeamCreateDto salesmanTeamCreateDto);

     SalesmanTeam salesmanTeamUpdateDtoToSalesmanTeam(SalesmanTeamUpdateDto salesmanTeamUpdateDto);

}
