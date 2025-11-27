package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record BranchPaymentMethodFilterDto(
                String search,
                List<String> branchPaymentMethodCodes,
                List<UUID> excludeCompanyPaymentMethodIds,
                List<UUID> companyPaymentMethodIds,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
