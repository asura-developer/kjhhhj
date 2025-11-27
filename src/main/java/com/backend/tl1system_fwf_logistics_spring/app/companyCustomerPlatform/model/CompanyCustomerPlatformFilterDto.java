package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerPlatform.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyCustomerPlatformFilterDto(
                String search,
                String customerPlatformTitle,
                List<UUID> excludeCompanyCustomerPlatformIds,
                List<String> companyCustomerPlatformCodes,
                Integer activeStatus,
                Integer enableStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
