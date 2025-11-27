package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuoteItemChargeSaveDto(
        UUID quoteItemChargeId,
        UUID itemChargeTypeId,
        String itemChargeTitle,
        UUID chargeableOptionId,
        Double quantity,
        Double amount,
        Double vatRate

) {
}
