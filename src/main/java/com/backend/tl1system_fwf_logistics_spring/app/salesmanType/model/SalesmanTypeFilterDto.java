package com.backend.tl1system_fwf_logistics_spring.app.salesmanType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record SalesmanTypeFilterDto(
                String search,
                List<String> salesmanTypeCodes,
                List<String> salesmanTypeTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
