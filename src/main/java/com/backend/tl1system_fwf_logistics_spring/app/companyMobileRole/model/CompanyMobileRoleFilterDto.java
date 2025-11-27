package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyMobileRoleFilterDto(
                String search,
                List<UUID> excludeCompanyMobileRoleIds,
                List<UUID> companyIds,
                List<String> companyMobileRoleCodes,
                String roleTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
