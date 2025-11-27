package com.backend.tl1system_fwf_logistics_spring.app.checkPoint.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CheckPointFilterDto(
                String search,
                List<String> checkPointCodes,
                String checkPointTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
