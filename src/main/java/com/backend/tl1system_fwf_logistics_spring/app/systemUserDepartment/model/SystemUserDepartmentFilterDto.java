package com.backend.tl1system_fwf_logistics_spring.app.systemUserDepartment.model;

import lombok.Builder;

import java.util.*;

@Builder
public record SystemUserDepartmentFilterDto(
                String search,
                List<String> systemUserDepartmentCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
