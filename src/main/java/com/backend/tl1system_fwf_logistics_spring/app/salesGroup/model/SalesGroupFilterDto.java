package com.backend.tl1system_fwf_logistics_spring.app.salesGroup.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record SalesGroupFilterDto(
                String search,
                List<String> salesGroupCodes,
                String salesGroupTitle,
                List<UUID> excludeSalesGroupIds,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
