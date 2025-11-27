package com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ChargeableOptionFilterDto(
                String search,
                List<String> chargeableOptionCodes,
                String chargeableOptionTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
