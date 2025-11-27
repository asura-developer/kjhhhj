package com.backend.tl1system_fwf_logistics_spring.app.site.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record SiteFilterDto(
                String search,
                List<UUID> companyIds,
                List<UUID> subCompanyIds,
                List<UUID> companySiteTypeIds,
                List<String> siteCodes,
                String siteTitle,
                Integer showLocationStatus,
                Integer showContactStatus,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
