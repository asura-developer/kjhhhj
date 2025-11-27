package com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model;

import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.QuoteItemChargeSaveDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuoteSectionSaveDto(
        UUID quoteSectionId,
        String sectionTitle,
        List<QuoteItemChargeSaveDto> quoteItemCharges,
        List<UUID> deletedQuoteItemChargeIds
) {}
