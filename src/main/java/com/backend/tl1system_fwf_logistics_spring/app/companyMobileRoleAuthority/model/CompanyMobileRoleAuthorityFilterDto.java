package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyMobileRoleAuthorityFilterDto(
                String search,
                List<String> companyMobileRoleAuthorityCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
