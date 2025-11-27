package com.backend.tl1system_fwf_logistics_spring.app.systemCustomerType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record SystemCustomerTypeFilterDto(
                String search,
                List<String> systemCustomerTypeCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
