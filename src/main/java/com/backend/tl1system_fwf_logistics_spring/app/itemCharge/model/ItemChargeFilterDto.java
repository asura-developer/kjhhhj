package com.backend.tl1system_fwf_logistics_spring.app.itemCharge.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ItemChargeFilterDto(
                String search,
                List<String> itemChargeCodes,
                String itemChargeTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
