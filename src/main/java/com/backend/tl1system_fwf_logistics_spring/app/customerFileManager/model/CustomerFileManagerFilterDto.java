package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CustomerFileManagerFilterDto(
        String search,
        @NotNull
        UUID customerId,
        String fileTitle,
        Integer activeStatus,
        Integer enableStatus,
        Integer operationStatus,
        List<String> requestFields,
        List<Map<String, String>> sorting) {

}
