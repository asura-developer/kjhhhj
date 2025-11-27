package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShipmentFilterDto(
                String search,
                List<String> mblNumbers,
                List<String> hblNumbers,
                List<String> jobNumbers,
                List<String> blCodes,
                List<String> invoicePackingNumbers,
                List<UUID> customerIds,
                List<UUID> finalDestinationAgentIds,
                List<UUID> shippingServiceIds,
                @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                LocalDateTime createdFromAt,
                @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                LocalDateTime createdToAt,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
