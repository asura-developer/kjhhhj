package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record IssuedShipmentBillCreateDto(
        UUID shipmentId,
        Integer issuedBillStatus
) {
}
