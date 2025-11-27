package com.backend.tl1system_fwf_logistics_spring.app.companyUserDepartment.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyUserDepartmentFilterDto(
                String search,
                List<String> companyUserDepartmentCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
