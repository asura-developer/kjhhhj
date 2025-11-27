package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanySystemRoleFilterDto(
        String search,
        List<UUID> excludeCompanySystemRoleIds,
        String roleTitle,
        Integer activeStatus,
        Integer enableStatus,
        List<UUID> companyIds,
        List<String> companySystemRoleCodes,
        List<String> requestFields,
        List<Map<String, String>> sorting
) {
}
