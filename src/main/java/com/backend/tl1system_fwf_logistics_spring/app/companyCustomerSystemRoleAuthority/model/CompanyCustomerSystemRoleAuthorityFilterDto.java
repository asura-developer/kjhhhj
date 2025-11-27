package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRoleAuthority.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyCustomerSystemRoleAuthorityFilterDto(
                String search,
                List<String> companyCustomerSystemRoleAuthorityCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
