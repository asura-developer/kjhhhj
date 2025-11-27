package com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AgentContactInfoSaveDto(
        UUID agentContactInfoId,
        UUID agentId,
        UUID shippingServiceId,
        String contactName,
        String contactPhone,
        String contactEmail,
        String contactFaxNumber,
        String contactFmcNumber

) {
}
