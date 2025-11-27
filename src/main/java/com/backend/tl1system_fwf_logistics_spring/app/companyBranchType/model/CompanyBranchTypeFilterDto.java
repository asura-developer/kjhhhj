package com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanyBranchTypeFilterDto(
                String search,
                List<String> companyIds,
                List<String> companyBranchTypeIds,
                List<String> companyBranchTypeCodes,
                String branchTypeTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer visibleStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
