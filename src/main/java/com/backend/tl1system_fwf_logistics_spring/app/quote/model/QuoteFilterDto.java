package com.backend.tl1system_fwf_logistics_spring.app.quote.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record QuoteFilterDto(
                String search,
                List<String> masterQuoteNumbers,
                List<UUID> shippingServiceIds,
                List<UUID> customerIds,

                List<String> salesReferenceIds,
                UUID createdBy,

                @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                LocalDateTime createdFromAt,
                @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                LocalDateTime createdToAt,
                @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                LocalDateTime activeFromAt,
                @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                LocalDateTime activeToAt,
                @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                LocalDateTime expireFromAt,
                @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
                LocalDateTime expireToAt,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
