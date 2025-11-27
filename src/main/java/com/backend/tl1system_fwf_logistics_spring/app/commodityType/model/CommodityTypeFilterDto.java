package com.backend.tl1system_fwf_logistics_spring.app.commodityType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CommodityTypeFilterDto(
                String search,
                List<String> commodityTypeCodes,
                String commodityTypeTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
