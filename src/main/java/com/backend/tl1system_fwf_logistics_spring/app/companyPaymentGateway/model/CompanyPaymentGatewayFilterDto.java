package com.backend.tl1system_fwf_logistics_spring.app.companyPaymentGateway.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyPaymentGatewayFilterDto(
                String search,
                List<String> companyPaymentGatewayCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
