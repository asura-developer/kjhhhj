package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyCustomerSystemAuthorityFilterDto(
                String search,
                List<UUID> excludeCompanyCustomerSystemAuthorityIds,
                List<UUID> companyIds,
                List<UUID> companyCustomerSystemModuleIds,
                List<String> systemAuthorityCodes,
                String authorityTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
