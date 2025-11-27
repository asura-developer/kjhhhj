package com.backend.tl1system_fwf_logistics_spring.app.quote.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuoteShipmentFilterDto(
        String masterQuoteNumber,
        @NotNull
        UUID shipmentId
) {}
