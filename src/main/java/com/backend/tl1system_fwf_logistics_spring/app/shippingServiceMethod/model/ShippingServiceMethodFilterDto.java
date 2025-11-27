package com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShippingServiceMethodFilterDto(
                String search,
                List<String> shippingServiceMethodCodes,
                List<UUID> includeShippingServiceMethodIds,
                List<UUID> shippingServiceIds,
                String shippingServiceMethodTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
