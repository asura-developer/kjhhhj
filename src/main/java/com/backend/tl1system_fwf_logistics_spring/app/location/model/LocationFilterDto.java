package com.backend.tl1system_fwf_logistics_spring.app.location.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record LocationFilterDto(
                String search,
                Integer activeStatus,
                Integer enableStatus,
                Integer visibleStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting
) {}
