package com.backend.tl1system_fwf_logistics_spring.app.shipmentCheckPoint.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShipmentCheckPointFilterDto(
                String search,
                List<String> shipmentCheckPointCodes,
                List<UUID> shipmentIds,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
