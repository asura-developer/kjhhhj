package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanySystemAuthorityFilterDto(String search,
                                              List<UUID> excludeCompanySystemAuthorityIds,
                                              List<UUID> companyIds,
                                              List<UUID> companySystemModuleIds,
                                              List<String> systemAuthorityCodes,
                                              String authorityTitle,
                                              Integer activeStatus,
                                              Integer enableStatus,
                                              List<String> requestFields,
                                              List<Map<String, String>> sorting) {
}
