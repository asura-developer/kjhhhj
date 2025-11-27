package com.backend.tl1system_fwf_logistics_spring.app.systemUserPosition.model;

import lombok.Builder;

import java.util.*;

@Builder
public record SystemUserPositionFilterDto(
                String search,
                List<String> systemUserPositionCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
