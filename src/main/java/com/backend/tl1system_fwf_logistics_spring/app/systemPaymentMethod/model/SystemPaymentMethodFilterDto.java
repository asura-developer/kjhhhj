package com.backend.tl1system_fwf_logistics_spring.app.systemPaymentMethod.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record SystemPaymentMethodFilterDto(
                String search,
                List<String> systemPaymentMethodCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
