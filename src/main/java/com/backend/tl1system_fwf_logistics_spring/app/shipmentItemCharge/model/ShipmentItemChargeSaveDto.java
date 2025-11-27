package com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentItemChargeSaveDto(
        UUID shipmentItemChargeId,
        UUID quoteId,
        UUID chargeableOptionId,
        UUID companyPaymentMethodId,
        UUID itemChargeTypeId,
        String itemChargeTitle,
        Double vatRate,
        Double quantity,
        Double amount
) {}
