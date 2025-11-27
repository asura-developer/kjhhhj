package com.backend.tl1system_fwf_logistics_spring.app.approachStatus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ApproachStatusFilterDto(
                String search,
                List<String> approachStatusCodes,
                String approachStatusTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
