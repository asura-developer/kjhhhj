package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyCustomerSystemAuthorityPlatformFilterDto(
                String search,
                List<String> companyCustomerSystemAuthorityPlatformCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
