package com.backend.tl1system_fwf_logistics_spring.app.subCompany.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record SubCompanyFilterDto(
                String search,
                List<UUID> companyIds,
                List<String> subCompanyIds,
                List<String> subCompanyCodes,
                String subCompanyTitle,Integer activeStatus,
                Integer enableStatus,
                Integer visibleStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting,
                String fileName) {

}
