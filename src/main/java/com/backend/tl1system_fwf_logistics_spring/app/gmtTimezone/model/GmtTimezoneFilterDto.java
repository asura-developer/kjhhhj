package com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record GmtTimezoneFilterDto(
                String search,
                List<String> gmtTimezoneCodes,
                String timezone,
                String gmt,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
