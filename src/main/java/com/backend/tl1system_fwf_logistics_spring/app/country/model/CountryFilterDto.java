package com.backend.tl1system_fwf_logistics_spring.app.country.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CountryFilterDto(
                String search,
                List<String> countryCodes,
                List<String> countryShortCodes,
                Integer showNextLocationStatus,
                String countryTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
