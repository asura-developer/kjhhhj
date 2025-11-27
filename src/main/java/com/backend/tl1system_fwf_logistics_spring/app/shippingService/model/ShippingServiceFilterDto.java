package com.backend.tl1system_fwf_logistics_spring.app.shippingService.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShippingServiceFilterDto(
                String search,
                Integer showOptionStatus,
                List<String> shippingServiceCodes,
                String shippingServiceTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
