package com.backend.tl1system_fwf_logistics_spring.app.customer.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CustomerFilterDto(
        String search,
        List<UUID> excludeCustomerIds,
        List<UUID> branchIds,
        List<UUID> operationBranchIds,
        List<UUID> companyIds,
        List<UUID> subCompanyIds,
        List<UUID> companyCustomerPlatformIds,
        List<UUID> companyCustomerTypeIds,
        List<UUID> customerSectorIds,
        List<String> salesReferenceIds,
        List<String> customerCodes,
        List<String> accountNumbers,
        List<String> usernames,
        String customerName,
        String fullName,
        String phoneNumber,
        String email,
        Integer parentCustomerStatus,
        Integer showLocationStatus,
        Integer activeStatus,
        Integer enableStatus,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdFromAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdToAt,
        List<String> requestFields,
        List<Map<String, String>> sorting
) { }
