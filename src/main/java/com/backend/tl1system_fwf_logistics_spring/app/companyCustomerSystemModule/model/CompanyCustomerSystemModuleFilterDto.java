package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyCustomerSystemModuleFilterDto(
                String search,
                Integer showAuthorityStatus,
                List<String> systemModuleCodes,
                String moduleTitle,
                Integer activeStatus,
                Integer enableStatus,
                List<UUID> companyIds,
                List<UUID> excludeCompanyCustomerSystemModuleIds,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
