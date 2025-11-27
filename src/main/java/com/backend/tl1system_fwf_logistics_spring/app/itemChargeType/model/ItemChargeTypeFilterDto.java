package com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ItemChargeTypeFilterDto(
                String search,
                List<UUID> excludeItemChargeTypeIds,
                List<String> itemChargeTypeCodes,
                String itemChargeTypeTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
