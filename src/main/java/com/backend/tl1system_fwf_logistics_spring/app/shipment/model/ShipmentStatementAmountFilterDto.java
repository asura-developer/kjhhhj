package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShipmentStatementAmountFilterDto(
                UUID shipmentId) {

}
