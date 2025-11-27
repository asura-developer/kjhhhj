package com.backend.tl1system_fwf_logistics_spring.app.commune.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CommuneFilterDto(
                String search,
                String communeTitle,
                List<String> communeCodes,
                List<String> communeShortCodes,
                List<UUID> countryIds,
                List<UUID> provinceIds,
                List<UUID> districtIds,
                Integer showNextLocationStatus,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
