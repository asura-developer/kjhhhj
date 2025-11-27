package com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentReimbursementItemChargeSaveDto(
        UUID shipmentReimbursementItemChargeId,
        UUID quoteId,
        UUID chargeableOptionId,
        UUID companyPaymentMethodId,
        UUID itemChargeTypeId,
        String itemChargeTitle,
        Double vatRate,
        Double quantity,
        Double amount
) {}
