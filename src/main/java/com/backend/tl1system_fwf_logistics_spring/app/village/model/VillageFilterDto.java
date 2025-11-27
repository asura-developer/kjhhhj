package com.backend.tl1system_fwf_logistics_spring.app.village.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record VillageFilterDto(
                String search,
                String villageTitle,
                List<String> villageCodes,
                List<String> villageShortCodes,
                List<UUID> countryIds,
                List<UUID> provinceIds,
                List<UUID> districtIds,
                List<UUID> communeIds,
                Integer showNextLocationStatus,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
