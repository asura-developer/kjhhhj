package com.backend.tl1system_fwf_logistics_spring.app.agent.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record AgentFilterDto(
                String search,
                Integer showLocationStatus,
                List<String> agentCodes,
                String agentName,
                String email,
                String contactName,
                String contactPhone,
                String faxNumber,
                String fmcNumber,
                String vatTin,
                List<UUID> countryIds,
                List<UUID> provinceIds,
                List<UUID> districtIds,
                List<UUID> communeIds,
                List<UUID> villageIds,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
