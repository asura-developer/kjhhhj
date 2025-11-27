package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record QuoteItemChargeFilterDto(
                String search,
                List<UUID> quoteIds,
                List<String> quoteItemChargeCodes,
                Integer showAllRecordStatus,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
