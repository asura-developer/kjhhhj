package com.backend.tl1system_fwf_logistics_spring.app.agent.model;

import com.backend.tl1system_fwf_logistics_spring.app.agentContactInfo.model.AgentContactInfoSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AgentCreateDto(
        @NotBlank
        String agentCode,
        @NotBlank
        String agentName,
        String vatTin,
        UUID countryId,
        UUID provinceId,
        UUID districtId,
        UUID communeId,
        UUID villageId,
        String address,
        UUID companyLogoFileId,
        String companyTitle,
        String companySubtitle,
        String description,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,

        List<AgentContactInfoSaveDto> agentContactInfos
) {}
