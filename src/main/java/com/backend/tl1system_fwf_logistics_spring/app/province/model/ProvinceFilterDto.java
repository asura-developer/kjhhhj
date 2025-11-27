package com.backend.tl1system_fwf_logistics_spring.app.province.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ProvinceFilterDto(
                String search,
                String provinceTitle,
                List<String> provinceCodes,
                List<String> provinceShortCodes,
                List<UUID> countryIds,
                Integer showNextLocationStatus,
                Integer activeStatus,
                Integer enableStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
