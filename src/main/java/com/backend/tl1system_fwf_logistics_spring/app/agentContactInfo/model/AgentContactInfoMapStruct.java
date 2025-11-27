package com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AgentContactInfoMapStruct {

    AgentContactInfo agentContactInfoCreateDtoToAgentContactInfo(AgentContactInfoCreateDto createDto);

    AgentContactInfo agentContactInfoUpdateDtoToAgentContactInfo(AgentContactInfoUpdateDto updateDto);

    @Mapping(target = "agent.agentId", source = "agentId")
    @Mapping(target = "shippingService.shippingServiceId", source = "shippingServiceId")
    AgentContactInfo agentContactInfoSaveDtoToAgentContactInfo(AgentContactInfoSaveDto saveDto);
}
