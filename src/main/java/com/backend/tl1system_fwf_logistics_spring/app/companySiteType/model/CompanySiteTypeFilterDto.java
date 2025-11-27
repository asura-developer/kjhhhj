package com.backend.tl1system_fwf_logistics_spring.app.companySiteType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanySiteTypeFilterDto(
                String search,
                List<String> systemSiteTypeCodes,
                String siteTypeTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
