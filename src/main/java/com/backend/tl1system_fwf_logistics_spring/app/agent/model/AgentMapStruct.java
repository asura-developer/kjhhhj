package com.backend.tl1system_fwf_logistics_spring.app.agent.model;

import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfoMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",uses = {AgentContactInfoMapStruct.class})
public interface AgentMapStruct {

     @Mapping(target = "companyLogoFile.fileManagerId", source = "companyLogoFileId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "village.villageId", source = "villageId")
     Agent agentCreateDtoToAgent(AgentCreateDto createDto);

     @Mapping(target = "companyLogoFile.fileManagerId", source = "companyLogoFileId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "village.villageId", source = "villageId")
     Agent agentUpdateDtoToAgent(AgentUpdateDto updateDto);

}
