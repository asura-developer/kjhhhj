package com.backend.tl1system_fwf_logistics_spring.app.quote.model;

import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.QuoteCommoditySaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSectionSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuoteCreateDto(
        UUID masterQuoteId,
        String masterQuoteNumber,
        @NotNull
        UUID customerId,

        UUID quoteId,
        UUID salesmanTeamId,
        String customerAddress,
        String contactName,
        String contactPhone,
        String contactEmail,
        String customerPosition,
        UUID shippingServiceId,
        UUID originCountryId,
        UUID originProvinceId,
        UUID originDistrictId,
        UUID originCommuneId,
        UUID originVillageId,
        UUID destinationCountryId,
        UUID destinationProvinceId,
        UUID destinationDistrictId,
        UUID destinationCommuneId,
        UUID destinationVillageId,
        Long paymentTermSecond,
        UUID currencyId,
        Double vatRate,
        String quoteRemark,
        List<QuoteCommoditySaveDto> quoteCommodities,
        List<QuoteSectionSaveDto> quoteSections,

        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime issuedAt,

        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,

        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,

        Integer copyStatus
) {

}
