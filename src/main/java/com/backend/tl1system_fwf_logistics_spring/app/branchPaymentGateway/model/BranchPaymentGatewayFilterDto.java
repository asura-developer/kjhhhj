package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record BranchPaymentGatewayFilterDto(
                String search,
                List<String> branchPaymentGatewayCodes,
                List<UUID> companyPaymentGatewayIds,
                List<UUID> excludeCompanyPaymentGatewayIds,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
