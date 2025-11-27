package com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record SalesmanTeamFilterDto(
                String search,
                List<UUID> excludeSalesmanTeamIds,
                List<String> salesReferenceIds,
                Integer inAuthStatus,
                Integer showRelationStatus,
                Integer activeStatus,
                Integer enableStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
