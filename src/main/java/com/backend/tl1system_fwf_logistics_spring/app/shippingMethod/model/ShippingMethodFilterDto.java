package com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShippingMethodFilterDto(
                String search,
                List<UUID> includeShippingMethodIds,
                List<UUID> shippingServiceIds,
                List<String> shippingMethodCodes,
                String shippingMethodTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
