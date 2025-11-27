package com.backend.tl1system_fwf_logistics_spring.app.companyUserPosition.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyUserPositionFilterDto(
                String search,
                List<String> companyUserPositionCodes,
                Integer activeStatus,
                Integer enableStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
