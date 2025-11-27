package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BranchCurrencyFilterDto(
                String search,
                List<UUID> excludeCurrencyIds,
                List<String> branchCurrencyIds,
                List<String> branchCurrencyCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
