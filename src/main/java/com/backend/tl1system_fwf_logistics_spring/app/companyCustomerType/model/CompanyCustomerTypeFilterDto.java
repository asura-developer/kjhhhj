package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyCustomerTypeFilterDto(
                String search,
                String customerTypeTitle,
                List<UUID> excludeCompanyCustomerTypeIds,
                List<String> companyCustomerTypeCodes,
                Integer activeStatus,
                Integer enableStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {
}
