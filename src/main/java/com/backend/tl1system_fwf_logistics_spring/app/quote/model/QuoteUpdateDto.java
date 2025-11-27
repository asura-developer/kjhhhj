package com.backend.tl1system_fwf_logistics_spring.app.quote.model;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.QuoteCommoditySaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSectionSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QuoteUpdateDto(
        UUID masterQuoteId,
        @NotNull
        UUID customerId,

        @NotNull UUID quoteId,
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
        List<UUID> deletedQuoteCommodityIds,

        List<QuoteSectionSaveDto> quoteSections,
        List<UUID> deletedQuoteSectionIds,

        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,

        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt
) {

}
