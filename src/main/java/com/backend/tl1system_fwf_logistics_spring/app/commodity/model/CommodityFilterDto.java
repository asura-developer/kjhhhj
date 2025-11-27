package com.backend.tl1system_fwf_logistics_spring.app.commodity.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CommodityFilterDto(
                String search,
                List<UUID> commodityTypeIds,
                List<String> commodityCodes,
                String commodityTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
