package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model.ShipmentItemChargeSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model.ShipmentReimbursementItemChargeSaveDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentStatementAmountCreateDto(
        @NotNull
        UUID shipmentId,
        UUID quoteId,
        List<ShipmentItemChargeSaveDto> shipmentItemCharges,
        List<ShipmentReimbursementItemChargeSaveDto> shipmentReimbursementItemCharges
) {}
