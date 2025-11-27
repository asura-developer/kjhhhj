package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerShipmentBillFilterDto(
        UUID shipmentId,
        List<UUID> shipmentRouteIds
) {}
