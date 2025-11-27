package com.backend.tl1system_fwf_logistics_spring.app.salesTeam.model;

import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeamSaveDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SalesTeamMapStruct {

     @Mapping(target = "salesGroup.salesGroupId", source = "salesGroupId")
     SalesTeam salesTeamCreateDtoToSalesTeam(SalesTeamCreateDto salesTeamCreateDto);

     @Mapping(target = "salesGroup.salesGroupId", source = "salesGroupId")
     SalesTeam salesTeamUpdateDtoToSalesTeam(SalesTeamUpdateDto salesTeamUpdateDto);

     @Mapping(target = "salesman.salesmanId", source = "salesmanId")
     SalesmanTeam salesmanTeamSaveDtoToSalesmanTeam(SalesmanTeamSaveDto salesmanTeamSaveDto);

}
