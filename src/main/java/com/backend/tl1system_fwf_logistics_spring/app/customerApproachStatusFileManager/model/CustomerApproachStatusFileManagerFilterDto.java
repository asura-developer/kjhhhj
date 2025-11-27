package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CustomerApproachStatusFileManagerFilterDto(
                String search,
                @NotNull
                UUID customerApproachStatusId,
                String fileTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
