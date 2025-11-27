package com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanySystemModuleFilterDto (
        String search,
        Integer showAuthorityStatus,
        List<String> systemModuleCodes,
        String moduleTitle,
        Integer activeStatus,
        Integer enableStatus,
        List<UUID> companyIds,
        List<UUID> excludeCompanySystemModuleIds,
        List<String> requestFields,
        List<Map<String, String>> sorting
) {
}
