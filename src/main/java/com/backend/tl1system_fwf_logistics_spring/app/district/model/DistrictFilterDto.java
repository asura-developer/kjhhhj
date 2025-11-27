package com.backend.tl1system_fwf_logistics_spring.app.district.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record DistrictFilterDto(
                String search,
                String districtTitle,
                List<String> districtCodes,
                List<String> districtShortCodes,
                List<UUID> countryIds,
                List<UUID> provinceIds,
                Integer showNextLocationStatus,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
